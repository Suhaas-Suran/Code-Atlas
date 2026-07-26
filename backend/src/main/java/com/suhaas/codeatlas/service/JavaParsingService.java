package com.suhaas.codeatlas.service;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseProblemException;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.suhaas.codeatlas.model.ParseFailure;
import com.suhaas.codeatlas.model.ParsedClass;
import com.suhaas.codeatlas.model.ParsedField;
import com.suhaas.codeatlas.model.ParsedMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class JavaParsingService {

    private static final Logger log = LoggerFactory.getLogger(JavaParsingService.class);

    public static class ParsingResult {
        public final List<ParsedClass> classes;
        public final List<ParseFailure> failures;

        public ParsingResult(List<ParsedClass> classes, List<ParseFailure> failures) {
            this.classes = classes;
            this.failures = failures;
        }
    }

    public ParsingResult parseFiles(Path repoRoot, List<String> relativeJavaFilePaths) {
        List<ParsedClass> classes = new ArrayList<>();
        List<ParseFailure> failures = new ArrayList<>();

        for (String relativePath : relativeJavaFilePaths) {
            Path absolutePath = repoRoot.resolve(relativePath);
            try {
                classes.addAll(parseSingleFile(absolutePath, relativePath));
            } catch (Exception e) {
                log.warn("Failed to parse {}: {}", relativePath, e.getMessage());
                failures.add(new ParseFailure(relativePath, summarize(e)));
            }
        }

        return new ParsingResult(classes, failures);
    }

    private List<ParsedClass> parseSingleFile(Path absolutePath, String relativePath) throws Exception {
        JavaParser parser = new JavaParser();
        ParseResult<CompilationUnit> result = parser.parse(absolutePath);

        if (!result.isSuccessful() || result.getResult().isEmpty()) {
            throw new ParseProblemException(result.getProblems());
        }

        CompilationUnit cu = result.getResult().get();
        String packageName = cu.getPackageDeclaration()
                .map(pd -> pd.getNameAsString())
                .orElse("");

        List<String> imports = cu.getImports().stream()
                .map(imp -> imp.getNameAsString())
                .toList();

        List<ParsedClass> parsedClasses = new ArrayList<>();

        for (TypeDeclaration<?> type : cu.getTypes()) {
            ParsedClass parsedClass = new ParsedClass();
            parsedClass.setName(type.getNameAsString());
            parsedClass.setPackageName(packageName);
            parsedClass.setFilePath(relativePath);
            parsedClass.setImports(imports);

            if (type.isClassOrInterfaceDeclaration()) {
                fillFromClassOrInterface(type.asClassOrInterfaceDeclaration(), parsedClass);
            } else if (type.isEnumDeclaration()) {
                fillFromEnum(type.asEnumDeclaration(), parsedClass);
            } else {
                // Annotation declarations and records: deliberate v1 scope cut.
                continue;
            }

            parsedClasses.add(parsedClass);
        }

        return parsedClasses;
    }

    private void fillFromClassOrInterface(ClassOrInterfaceDeclaration decl, ParsedClass parsedClass) {
        if (decl.isInterface()) {
            parsedClass.setKind(ParsedClass.Kind.INTERFACE);
            parsedClass.setImplementedInterfaces(
                    decl.getExtendedTypes().stream().map(ClassOrInterfaceType::getNameAsString).toList()
            );
        } else {
            parsedClass.setKind(ParsedClass.Kind.CLASS);
            decl.getExtendedTypes().stream().findFirst()
                    .ifPresent(t -> parsedClass.setSuperclass(t.getNameAsString()));
            parsedClass.setImplementedInterfaces(
                    decl.getImplementedTypes().stream().map(ClassOrInterfaceType::getNameAsString).toList()
            );
        }

        for (FieldDeclaration field : decl.getFields()) {
            String typeName = field.getElementType().asString();
            for (VariableDeclarator variable : field.getVariables()) {
                parsedClass.getFields().add(new ParsedField(variable.getNameAsString(), typeName));
            }
        }

        for (MethodDeclaration method : decl.getMethods()) {
            List<String> paramTypes = method.getParameters().stream()
                    .map(p -> p.getType().asString())
                    .toList();
            parsedClass.getMethods().add(
                    new ParsedMethod(method.getNameAsString(), method.getType().asString(), paramTypes)
            );
        }
    }

    private void fillFromEnum(EnumDeclaration decl, ParsedClass parsedClass) {
        parsedClass.setKind(ParsedClass.Kind.ENUM);
        parsedClass.setImplementedInterfaces(
                decl.getImplementedTypes().stream().map(ClassOrInterfaceType::getNameAsString).toList()
        );

        for (FieldDeclaration field : decl.getFields()) {
            String typeName = field.getElementType().asString();
            for (VariableDeclarator variable : field.getVariables()) {
                parsedClass.getFields().add(new ParsedField(variable.getNameAsString(), typeName));
            }
        }

        for (MethodDeclaration method : decl.getMethods()) {
            List<String> paramTypes = method.getParameters().stream()
                    .map(p -> p.getType().asString())
                    .toList();
            parsedClass.getMethods().add(
                    new ParsedMethod(method.getNameAsString(), method.getType().asString(), paramTypes)
            );
        }
    }

    private String summarize(Exception e) {
        if (e instanceof ParseProblemException ppe && !ppe.getProblems().isEmpty()) {
            return ppe.getProblems().get(0).getMessage();
        }
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }
}