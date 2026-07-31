import { useEffect, useState, useMemo, useCallback } from 'react';
import ReactFlow, { Background, Controls, MiniMap } from 'reactflow';
import 'reactflow/dist/style.css';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const COLUMN_WIDTH = 280;
const ROW_HEIGHT = 90;

const KIND_STYLE = {
    CLASS: { background: '#182238', border: '#3E6E68' },
    INTERFACE: { background: '#182238', border: '#C9A227' },
    ENUM: { background: '#182238', border: '#C1502E' },
};

const EDGE_COLORS = { EXTENDS: '#C9A227', IMPLEMENTS: '#4FB3A6', USES: '#5B6B8C' };

function layoutGraph(nodes, edges) {
    const packages = [...new Set(nodes.map((n) => n.packageName))].sort();
    const packageIndex = new Map(packages.map((pkg, i) => [pkg, i]));
    const countPerPackage = new Map();

    const positionedNodes = nodes.map((n) => {
        const col = packageIndex.get(n.packageName);
        const row = countPerPackage.get(n.packageName) || 0;
        countPerPackage.set(n.packageName, row + 1);
        const kindStyle = KIND_STYLE[n.kind] || { background: '#182238', border: '#5B6B8C' };

        return {
            id: n.id,
            position: { x: col * COLUMN_WIDTH, y: row * ROW_HEIGHT },
            data: { label: n.label },
            baseStyle: {
                background: kindStyle.background,
                border: `1.5px solid ${kindStyle.border}`,
                borderRadius: 5,
                padding: 8,
                fontSize: 12,
                fontFamily: 'IBM Plex Mono, monospace',
                color: '#EAEEF6',
                width: 180,
            },
        };
    });

    const positionedEdges = edges.map((e) => ({
        id: `${e.source}->${e.target}-${e.type}`,
        source: e.source,
        target: e.target,
        label: e.type,
        edgeType: e.type,
        labelStyle: { fill: '#8A97B5', fontFamily: 'IBM Plex Mono, monospace', fontSize: 9 },
        labelBgStyle: { fill: '#131E33', stroke: '#253352', strokeWidth: 1 },
        labelBgPadding: [4, 2],
        labelBgBorderRadius: 3,
        baseStyle: {
            stroke: EDGE_COLORS[e.type] || '#5B6B8C',
            strokeDasharray: e.type === 'USES' ? '4 3' : undefined,
        },
    }));

    return { positionedNodes, positionedEdges };
}

function GraphView({ repoId }) {
    const [graphData, setGraphData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [selectedNodeId, setSelectedNodeId] = useState(null);
    const [interactive, setInteractive] = useState(true);

    useEffect(() => {
        fetch(`${API_BASE_URL}/api/repos/${repoId}/graph`)
            .then((res) => res.json())
            .then(setGraphData)
            .finally(() => setLoading(false));
    }, [repoId]);

    const { positionedNodes, positionedEdges } = useMemo(() => {
        if (!graphData) return { positionedNodes: [], positionedEdges: [] };
        return layoutGraph(graphData.nodes, graphData.edges);
    }, [graphData]);

    const { displayNodes, displayEdges } = useMemo(() => {
        if (!selectedNodeId) {
            return {
                displayNodes: positionedNodes.map((n) => ({ ...n, style: n.baseStyle })),
                displayEdges: positionedEdges.map((e) => ({
                    ...e, style: e.baseStyle, animated: e.edgeType === 'USES',
                })),
            };
        }

        const connectedEdges = positionedEdges.filter(
            (e) => e.source === selectedNodeId || e.target === selectedNodeId
        );
        const connectedNodeIds = new Set([selectedNodeId]);
        connectedEdges.forEach((e) => { connectedNodeIds.add(e.source); connectedNodeIds.add(e.target); });
        const connectedEdgeIds = new Set(connectedEdges.map((e) => e.id));

        const displayNodes = positionedNodes.map((n) => ({
            ...n,
            style: {
                ...n.baseStyle,
                opacity: connectedNodeIds.has(n.id) ? 1 : 0.12,
                boxShadow: n.id === selectedNodeId ? '0 0 0 2px #C9A227' : 'none',
            },
        }));

        const displayEdges = positionedEdges.map((e) => {
            const isConnected = connectedEdgeIds.has(e.id);
            return {
                ...e,
                style: { ...e.baseStyle, opacity: isConnected ? 1 : 0.06 },
                animated: isConnected && e.edgeType === 'USES',
                zIndex: isConnected ? 1 : 0,
            };
        });

        return { displayNodes, displayEdges };
    }, [positionedNodes, positionedEdges, selectedNodeId]);

    const handleNodeClick = useCallback((_e, node) => {
        setSelectedNodeId((prev) => (prev === node.id ? null : node.id));
    }, []);
    const handlePaneClick = useCallback(() => setSelectedNodeId(null), []);

    if (loading) return <div style={{ padding: '2rem', color: 'var(--muted)', fontFamily: 'var(--font-mono)' }}>loading graph…</div>;
    if (!graphData || graphData.nodes.length === 0) {
        return <div style={{ padding: '2rem', color: 'var(--muted)', fontFamily: 'var(--font-mono)' }}>no classes found to graph</div>;
    }

    return (
        <div style={{ height: 'calc(100vh - 48px)', width: '100%', background: '#0D1524' }}>
            <ReactFlow
                nodes={displayNodes}
                edges={displayEdges}
                onNodeClick={handleNodeClick}
                onPaneClick={handlePaneClick}
                proOptions={{ hideAttribution: true }}
                nodesDraggable={interactive}
                nodesConnectable={interactive}
                elementsSelectable={interactive}
                panOnDrag={interactive}
                zoomOnScroll={interactive}
                zoomOnPinch={interactive}
                zoomOnDoubleClick={interactive}
                fitView
            >
                <Background color="#22304C" gap={18} />
                <Controls onInteractiveChange={setInteractive} />
                <MiniMap
                    style={{ background: '#131E33' }}
                    maskColor="rgba(13,21,36,0.7)"
                    nodeColor={(n) => n.style?.border || '#5B6B8C'}
                />
            </ReactFlow>
        </div>
    );
}

export default GraphView;