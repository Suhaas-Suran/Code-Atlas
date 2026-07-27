import { useState } from 'react';

function FileTreeNode({ node, onFileSelect, selectedPath }) {
    const [expanded, setExpanded] = useState(false);
    const isDirectory = node.type === 'DIRECTORY';

    function handleClick() {
        if (isDirectory) {
            setExpanded(!expanded);
        } else {
            onFileSelect(node.path);
        }
    }

    const isSelected = node.path === selectedPath;

    return (
        <div style={{ marginLeft: '1rem' }}>
            <div
                onClick={handleClick}
                style={{
                    cursor: 'pointer',
                    padding: '2px 4px',
                    backgroundColor: isSelected ? '#e0e0ff' : 'transparent',
                    fontWeight: isDirectory ? 'bold' : 'normal',
                }}
            >
                {isDirectory ? (expanded ? '📂' : '📁') : '📄'} {node.name}
            </div>

            {isDirectory && expanded && (
                <div>
                    {node.children.map((child) => (
                        <FileTreeNode
                            key={child.path}
                            node={child}
                            onFileSelect={onFileSelect}
                            selectedPath={selectedPath}
                        />
                    ))}
                </div>
            )}
        </div>
    );
}

export default FileTreeNode;