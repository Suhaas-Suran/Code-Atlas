import { useState, useEffect } from 'react';
import Editor from '@monaco-editor/react';
import FileTreeNode from './FileTreeNode';
import GraphView from './GraphView';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

function CompassMark({ size = 28 }) {
    return (
        <svg width={size} height={size} viewBox="0 0 32 32" fill="none">
            <circle cx="16" cy="16" r="14.5" stroke="var(--brass)" strokeWidth="1" />
            <path d="M16 4 L18.5 15.5 L16 28 L13.5 15.5 Z" fill="var(--brass)" opacity="0.9" />
            <path d="M4 16 L15.5 13.5 L28 16 L15.5 18.5 Z" fill="var(--teal)" opacity="0.7" />
            <circle cx="16" cy="16" r="1.6" fill="var(--ink)" />
        </svg>
    );
}

function TabButton({ active, onClick, children }) {
    return (
        <button
            onClick={onClick}
            style={{
                padding: '0.5rem 0.85rem',
                border: 'none',
                borderBottom: active ? '2px solid var(--brass)' : '2px solid transparent',
                background: 'none',
                cursor: 'pointer',
                color: active ? 'var(--ink)' : 'var(--muted)',
                fontFamily: 'var(--font-sans)',
                fontWeight: active ? 600 : 500,
                fontSize: '0.85rem',
            }}
        >
            {children}
        </button>
    );
}

function LegendRow({ label, value, accent, last }) {
    return (
        <div style={{
            display: 'flex', justifyContent: 'space-between', padding: '0.2rem 0',
            borderBottom: last ? 'none' : '1px solid var(--line)', color: 'var(--muted)',
        }}>
            <span>{label}</span>
            <span style={{ color: accent || 'var(--ink)', fontWeight: 600 }}>{value}</span>
        </div>
    );
}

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
    const [searchQuery, setSearchQuery] = useState('');
    const [searchResults, setSearchResults] = useState([]);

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
            const response = await fetch(`${API_BASE_URL}/api/repos/${repo.repoId}/files?path=${encodeURIComponent(path)}`);
            if (!response.ok) throw new Error('Could not load file');
            setFileContent(await response.text());
        } catch (err) {
            setFileContent(`// Error loading file: ${err.message}`);
        } finally {
            setFileLoading(false);
        }
    }

    async function handleSearch(query) {
        setSearchQuery(query);
        if (!query.trim()) { setSearchResults([]); return; }
        try {
            const response = await fetch(`${API_BASE_URL}/api/repos/${repo.repoId}/search?q=${encodeURIComponent(query)}`);
            const data = await response.json();
            setSearchResults(data.results);
        } catch {
            setSearchResults([]);
        }
    }

    function handleResultClick(result) {
        setViewMode('explorer');
        handleFileSelect(result.filePath);
        setSearchResults([]);
        setSearchQuery('');
    }

    function handleGoHome() {
        setRepo(null);
        setStats(null);
        setViewMode('explorer');
        setSelectedPath(null);
        setFileContent('');
        setSearchQuery('');
        setSearchResults([]);
        setGithubUrl('');
        setError(null);
    }

    if (repo) {
        return (
            <div style={{ display: 'flex', flexDirection: 'column', height: '100vh', fontFamily: 'var(--font-sans)', background: 'var(--bg)', color: 'var(--ink)' }}>
                <div style={{ display: 'flex', alignItems: 'center', borderBottom: '1px solid var(--line)', padding: '0 0.75rem', height: '48px', background: 'var(--panel)' }}>
                    <div
                        onClick={handleGoHome}
                        style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginRight: '1.25rem', cursor: 'pointer' }}
                        title="Import a different repository"
                    >
                        <CompassMark size={18} />
                        <span style={{ fontFamily: 'var(--font-display)', fontWeight: 600, fontSize: '1rem' }}>Code Atlas</span>
                    </div>

                    <TabButton active={viewMode === 'explorer'} onClick={() => setViewMode('explorer')}>Explorer</TabButton>
                    <TabButton active={viewMode === 'graph'} onClick={() => setViewMode('graph')}>Dependency Graph</TabButton>

                    <div style={{ position: 'relative', marginLeft: 'auto' }}>
                        <input
                            type="text"
                            value={searchQuery}
                            onChange={(e) => handleSearch(e.target.value)}
                            placeholder="search classes, methods, files…"
                            style={{
                                padding: '0.4rem 0.65rem', width: '260px', background: 'var(--bg)',
                                border: '1px solid var(--line)', borderRadius: '4px', color: 'var(--ink)',
                                fontFamily: 'var(--font-mono)', fontSize: '0.8rem', outline: 'none',
                            }}
                        />
                        {searchResults.length > 0 && (
                            <div style={{
                                position: 'absolute', top: 'calc(100% + 6px)', right: 0, width: '360px', maxHeight: '420px',
                                overflowY: 'auto', background: 'var(--panel)', border: '1px solid var(--line)', borderRadius: '6px',
                                boxShadow: '0 8px 24px rgba(0,0,0,0.4)', zIndex: 10,
                            }}>
                                {searchResults.map((r, i) => (
                                    <div
                                        key={i}
                                        onClick={() => handleResultClick(r)}
                                        style={{
                                            padding: '0.55rem 0.75rem', cursor: 'pointer',
                                            borderBottom: i < searchResults.length - 1 ? '1px solid var(--line)' : 'none',
                                            fontFamily: 'var(--font-mono)', fontSize: '0.78rem', display: 'flex', gap: '0.5rem', alignItems: 'baseline',
                                        }}
                                        onMouseEnter={(e) => e.currentTarget.style.background = 'var(--panel-raised)'}
                                        onMouseLeave={(e) => e.currentTarget.style.background = 'transparent'}
                                    >
                                        <span style={{ color: 'var(--brass)', fontSize: '0.65rem', fontWeight: 600, minWidth: '48px' }}>{r.type}</span>
                                        <span>{r.label}</span>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>
                </div>

                <div style={{ flex: 1, display: 'flex', overflow: 'hidden' }}>
                    {viewMode === 'explorer' ? (
                        <>
                            <div style={{ width: '300px', overflowY: 'auto', borderRight: '1px solid var(--line)', padding: '0.85rem', background: 'var(--panel)' }}>
                                <h3 style={{ fontSize: '0.78rem', fontFamily: 'var(--font-mono)', color: 'var(--muted)', wordBreak: 'break-all', fontWeight: 500, margin: '0 0 0.6rem 0' }}>
                                    {repo.githubUrl.replace('https://github.com/', '')}
                                </h3>

                                {stats && (
                                    <div style={{ background: 'var(--bg)', border: '1px solid var(--line)', borderRadius: '5px', padding: '0.6rem 0.7rem', marginBottom: '0.9rem', fontFamily: 'var(--font-mono)', fontSize: '0.72rem' }}>
                                        <LegendRow label="files" value={repo.totalFiles} />
                                        <LegendRow label="java" value={repo.javaFileCount} />
                                        <LegendRow label="classes" value={stats.classCount} />
                                        <LegendRow label="interfaces" value={stats.interfaceCount} accent="var(--brass)" />
                                        <LegendRow label="controllers" value={stats.controllerCount} />
                                        <LegendRow label="services" value={stats.serviceCount} />
                                        <LegendRow label="repositories" value={stats.repositoryCount} last />
                                    </div>
                                )}

                                <FileTreeNode
                                    node={{ ...repo.fileTree, name: repo.githubUrl.replace(/\/$/, '').split('/').pop() }}
                                    onFileSelect={handleFileSelect}
                                    selectedPath={selectedPath}
                                />
                            </div>

                            <div style={{ flex: 1 }}>
                                {selectedPath ? (
                                    <Editor
                                        height="100%"
                                        theme="vs-dark"
                                        language={selectedPath.endsWith('.java') ? 'java' : 'plaintext'}
                                        value={fileLoading ? '// loading…' : fileContent}
                                        options={{ readOnly: true, minimap: { enabled: false }, fontFamily: 'IBM Plex Mono', fontSize: 13 }}
                                    />
                                ) : (
                                    <div style={{ height: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--muted)', fontFamily: 'var(--font-mono)', fontSize: '0.85rem' }}>
                                        select a file to view its contents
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
        <div style={{
            minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
            background: `
        repeating-radial-gradient(circle at 18% 24%, transparent 0px, transparent 42px, rgba(201,162,39,0.045) 43px, rgba(201,162,39,0.045) 44px),
        repeating-radial-gradient(circle at 85% 78%, transparent 0px, transparent 55px, rgba(79,179,166,0.045) 56px, rgba(79,179,166,0.045) 57px),
        var(--bg)
      `,
            fontFamily: 'var(--font-sans)', padding: '2rem',
        }}>
            <div style={{ maxWidth: 480, width: '100%', textAlign: 'center' }}>
                <div style={{ display: 'flex', justifyContent: 'center', marginBottom: '1.25rem' }}>
                    <CompassMark size={36} />
                </div>
                <h1 style={{ fontFamily: 'var(--font-display)', fontWeight: 600, fontSize: '2.75rem', color: 'var(--ink)', margin: 0, letterSpacing: '-0.01em' }}>
                    Code Atlas
                </h1>
                <p style={{ color: 'var(--muted)', fontSize: '0.95rem', marginTop: '0.6rem', marginBottom: '2.25rem' }}>
                    Paste a public repository. Read its shape before you read its code.
                </p>

                <form onSubmit={handleImport}>
                    <div style={{ display: 'flex', alignItems: 'center', background: 'var(--panel)', border: '1px solid var(--line)', borderRadius: '6px', padding: '0.15rem 0.15rem 0.15rem 0.9rem' }}>
                        <span style={{ color: 'var(--brass)', fontFamily: 'var(--font-mono)', fontSize: '0.85rem', marginRight: '0.5rem' }}>⌁</span>
                        <input
                            type="text"
                            value={githubUrl}
                            onChange={(e) => setGithubUrl(e.target.value)}
                            placeholder="github.com/owner/repo"
                            disabled={loading}
                            style={{ flex: 1, border: 'none', outline: 'none', background: 'transparent', color: 'var(--ink)', fontFamily: 'var(--font-mono)', fontSize: '0.9rem', padding: '0.65rem 0' }}
                        />
                        <button
                            type="submit"
                            disabled={loading || !githubUrl}
                            style={{
                                border: 'none', borderRadius: '4px', padding: '0.55rem 1.1rem',
                                background: loading || !githubUrl ? 'var(--line)' : 'var(--brass)',
                                color: loading || !githubUrl ? 'var(--muted)' : '#1A1305',
                                fontFamily: 'var(--font-sans)', fontWeight: 600, fontSize: '0.85rem',
                                cursor: loading || !githubUrl ? 'default' : 'pointer', whiteSpace: 'nowrap',
                            }}
                        >
                            {loading ? 'Charting…' : 'Chart it →'}
                        </button>
                    </div>
                </form>

                {error && <p style={{ color: 'var(--clay)', fontSize: '0.85rem', marginTop: '1rem', fontFamily: 'var(--font-mono)' }}>{error}</p>}
            </div>
        </div>
    );
}

export default App;