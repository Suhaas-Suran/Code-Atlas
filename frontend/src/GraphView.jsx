import { useEffect, useState, useMemo, useCallback } from 'react';
import ReactFlow, { Background, Controls, MiniMap } from 'reactflow';
import 'reactflow/dist/style.css';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const COLUMN_WIDTH = 280;
const ROW_HEIGHT = 90;

const KIND_COLORS = {
    CLASS: '#d6e8ff',
    INTERFACE: '#d6ffe0',
    ENUM: '#ffe8d6',
};

const EDGE_COLORS = {
    EXTENDS: '#2563eb',
    IMPLEMENTS: '#16a34a',
    USES: '#999',
};

function layoutGraph(nodes, edges) {
    const packages = [...new Set(nodes.map((n) => n.packageName))].sort();
    const packageIndex = new Map(packages.map((pkg, i) => [pkg, i]));
    const countPerPackage = new Map();

    const positionedNodes = nodes.map((n) => {
        const col = packageIndex.get(n.packageName);
        const row = countPerPackage.get(n.packageName) || 0;
        countPerPackage.set(n.packageName, row + 1);

        return {
            id: n.id,
            position: { x: col * COLUMN_WIDTH, y: row * ROW_HEIGHT },
            data: { label: n.label },
            baseStyle: {
                background: KIND_COLORS[n.kind] || '#eee',
                border: '1px solid #999',
                borderRadius: 4,
                padding: 8,
                fontSize: 12,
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
        baseStyle: { stroke: EDGE_COLORS[e.type] || '#999' },
    }));

    return { positionedNodes, positionedEdges };
}

function GraphView({ repoId }) {
    const [graphData, setGraphData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [selectedNodeId, setSelectedNodeId] = useState(null);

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

    // Re-derive display styling whenever the selection changes - the underlying
    // graph structure (positionedNodes/positionedEdges) never changes here.
    const { displayNodes, displayEdges } = useMemo(() => {
        if (!selectedNodeId) {
            const displayNodes = positionedNodes.map((n) => ({ ...n, style: n.baseStyle }));
            const displayEdges = positionedEdges.map((e) => ({
                ...e,
                style: e.baseStyle,
                animated: e.edgeType === 'USES',
            }));
            return { displayNodes, displayEdges };
        }

        const connectedEdges = positionedEdges.filter(
            (e) => e.source === selectedNodeId || e.target === selectedNodeId
        );
        const connectedNodeIds = new Set([selectedNodeId]);
        connectedEdges.forEach((e) => {
            connectedNodeIds.add(e.source);
            connectedNodeIds.add(e.target);
        });
        const connectedEdgeIds = new Set(connectedEdges.map((e) => e.id));

        const displayNodes = positionedNodes.map((n) => ({
            ...n,
            style: {
                ...n.baseStyle,
                opacity: connectedNodeIds.has(n.id) ? 1 : 0.12,
                boxShadow: n.id === selectedNodeId ? '0 0 0 2px #1e293b' : 'none',
            },
        }));

        const displayEdges = positionedEdges.map((e) => {
            const isConnected = connectedEdgeIds.has(e.id);
            return {
                ...e,
                style: { ...e.baseStyle, opacity: isConnected ? 1 : 0.08 },
                animated: isConnected && e.edgeType === 'USES',
                zIndex: isConnected ? 1 : 0,
            };
        });

        return { displayNodes, displayEdges };
    }, [positionedNodes, positionedEdges, selectedNodeId]);

    const handleNodeClick = useCallback((_event, node) => {
        setSelectedNodeId((prev) => (prev === node.id ? null : node.id));
    }, []);

    const handlePaneClick = useCallback(() => {
        setSelectedNodeId(null);
    }, []);

    if (loading) return <div style={{ padding: '2rem' }}>Loading graph...</div>;
    if (!graphData || graphData.nodes.length === 0) {
        return <div style={{ padding: '2rem' }}>No classes found to graph.</div>;
    }

    return (
        <div style={{ height: 'calc(100vh - 41px)', width: '100%' }}>
            <ReactFlow
                nodes={displayNodes}
                edges={displayEdges}
                onNodeClick={handleNodeClick}
                onPaneClick={handlePaneClick}
                fitView
            >
                <Background />
                <Controls />
                <MiniMap />
            </ReactFlow>
        </div>
    );
}

export default GraphView;