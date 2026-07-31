import { useState } from 'react';

function FileTreeNode({ node, onFileSelect, selectedPath }) {
    const [expanded, setExpanded] = useState(false);
    const isDirectory = node.type === 'DIRECTORY';
    const isSelected = node.path === selectedPath;

    function handleClick() {
        if (isDirectory) setExpanded(!expanded);
        else onFileSelect(node.path);
    }

    return (
        <div style={{ marginLeft: '0.85rem', borderLeft: '1px solid var(--line)', paddingLeft: '0.6rem' }}>
            <div
                onClick={handleClick}
                style={{
                    cursor: 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    gap: '0.4rem',
                    padding: '3px 6px',
                    borderRadius: '3px',
                    background: isSelected ? 'var(--panel-raised)' : 'transparent',
                    borderLeft: isSelected ? '2px solid var(--brass)' : '2px solid transparent',
                    fontFamily: 'var(--font-mono)',
                    fontSize: '12.5px',
                    color: isDirectory ? 'var(--ink)' : 'var(--muted)',
                }}
                onMouseEnter={(e) => { if (!isSelected) e.currentTarget.style.background = 'var(--panel-raised)'; }}
                onMouseLeave={(e) => { if (!isSelected) e.currentTarget.style.background = 'transparent'; }}
            >
                {isDirectory ? (
                    <span style={{
                        color: 'var(--brass)', width: '10px', display: 'inline-block',
                        transform: expanded ? 'rotate(90deg)' : 'none', transition: 'transform 0.12s',
                    }}>▸</span>
                ) : (
                    <span style={{ color: 'var(--teal)', width: '10px', display: 'inline-block', fontSize: '9px' }}>●</span>
                )}
                <span>{node.name}</span>
            </div>

            {isDirectory && expanded && (
                <div>
                    {node.children.map((child) => (
                        <FileTreeNode key={child.path} node={child} onFileSelect={onFileSelect} selectedPath={selectedPath} />
                    ))}
                </div>
            )}
        </div>
    );
}

export default FileTreeNode;