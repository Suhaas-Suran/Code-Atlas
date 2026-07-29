import { useState, useEffect } from 'react';
import Editor from '@monaco-editor/react';
import FileTreeNode from './FileTreeNode';
import GraphView from './GraphView';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

function App() {
    const [githubUrl, setGithubUrl] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [repo, setRepo] = useState(null);
    const [stats, setStats] = useState(null);
    const [viewMode, setViewMode] = useState('explorer');

    const [selectedPath, setSelectedPath] = useState(null);
    const [fileContent, setFileContent] = useState('');
    const [fileLoading, setFileLoading] = useState(false);

    useEffect(() => {
        if (!repo) return;

        fetch(`${API_BASE_URL}/api/repos/${repo.repoId}/stats`)
            .then((res) => res.json())
            .then(setStats)
            .catch(() => setStats(null));
    }, [repo]);

    async function handleImport(e) {
        e.preventDefault();
        setLoading(true);
        setError(null);

        try {
            const response = await fetch(`${API_BASE_URL}/api/repos/import`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ githubUrl }),
            });

            if (!response.ok) {
                const errorBody = await response.json();
                throw new Error(errorBody.message || 'Import failed');
            }

            const data = await response.json();
            setRepo(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    async function handleFileSelect(path) {
        setSelectedPath(path);
        setFileLoading(true);
        try {
            const response = await fetch(
                `${API_BASE_URL}/api/repos/${repo.repoId}/files?path=${encodeURIComponent(path)}`
            );
            if (!response.ok) {
                throw new Error('Could not load file');
            }
            const text = await response.text();
            setFileContent(text);
        } catch (err) {
            setFileContent(`// Error loading file: ${err.message}`);
        } finally {
            setFileLoading(false);
        }
    }

    if (repo) {
        return (
            <div style={{ display: 'flex', flexDirection: 'column', height: '100vh', fontFamily: 'sans-serif' }}>
                <div style={{ display: 'flex', borderBottom: '1px solid #ccc' }}>
                    <button
                        onClick={() => setViewMode('explorer')}
                        style={{
                            padding: '0.5rem 1rem',
                            border: 'none',
                            borderBottom: viewMode === 'explorer' ? '2px solid #2563eb' : '2px solid transparent',
                            background: 'none',
                            cursor: 'pointer',
                            fontWeight: viewMode === 'explorer' ? 'bold' : 'normal',
                        }}
                    >
                        Explorer
                    </button>
                    <button
                        onClick={() => setViewMode('graph')}
                        style={{
                            padding: '0.5rem 1rem',
                            border: 'none',
                            borderBottom: viewMode === 'graph' ? '2px solid #2563eb' : '2px solid transparent',
                            background: 'none',
                            cursor: 'pointer',
                            fontWeight: viewMode === 'graph' ? 'bold' : 'normal',
                        }}
                    >
                        Dependency Graph
                    </button>
                </div>

                <div style={{ flex: 1, display: 'flex', overflow: 'hidden' }}>
                    {viewMode === 'explorer' ? (
                        <>
                            <div style={{ width: '300px', overflowY: 'auto', borderRight: '1px solid #ccc', padding: '0.5rem' }}>
                                <h3 style={{ fontSize: '0.9rem', wordBreak: 'break-all' }}>{repo.githubUrl}</h3>
                                <p style={{ fontSize: '0.8rem', color: '#666' }}>
                                    {repo.totalFiles} files, {repo.javaFileCount} Java
                                </p>
                                {stats && (
                                    <div style={{ fontSize: '0.75rem', color: '#444', marginBottom: '0.5rem' }}>
                                        <div>{stats.classCount} classes · {stats.interfaceCount} interfaces</div>
                                        <div>{stats.controllerCount} controllers · {stats.serviceCount} services · {stats.repositoryCount} repos</div>
                                    </div>
                                )}
                                <FileTreeNode
                                    node={repo.fileTree}
                                    onFileSelect={handleFileSelect}
                                    selectedPath={selectedPath}
                                />
                            </div>

                            <div style={{ flex: 1 }}>
                                {selectedPath ? (
                                    <Editor
                                        height="100%"
                                        language={selectedPath.endsWith('.java') ? 'java' : 'plaintext'}
                                        value={fileLoading ? '// Loading...' : fileContent}
                                        options={{ readOnly: true, minimap: { enabled: false } }}
                                    />
                                ) : (
                                    <div style={{ padding: '2rem', color: '#666' }}>
                                        Select a file from the tree to view its contents.
                                    </div>
                                )}
                            </div>
                        </>
                    ) : (
                        <GraphView repoId={repo.repoId} />
                    )}
                </div>
            </div>
        );
    }

    return (
        <div style={{ padding: '2rem', fontFamily: 'sans-serif', maxWidth: 500, margin: '0 auto' }}>
            <h1>Code Atlas</h1>
            <p>Paste a public GitHub repository URL to visualize its structure.</p>

            <form onSubmit={handleImport}>
                <input
                    type="text"
                    value={githubUrl}
                    onChange={(e) => setGithubUrl(e.target.value)}
                    placeholder="https://github.com/owner/repo"
                    style={{ width: '100%', padding: '0.5rem', fontSize: '1rem' }}
                    disabled={loading}
                />
                <button
                    type="submit"
                    disabled={loading || !githubUrl}
                    style={{ marginTop: '0.5rem', padding: '0.5rem 1rem' }}
                >
                    {loading ? 'Importing...' : 'Import'}
                </button>
            </form>

            {error && <p style={{ color: 'red' }}>{error}</p>}
        </div>
    );
}

export default App;