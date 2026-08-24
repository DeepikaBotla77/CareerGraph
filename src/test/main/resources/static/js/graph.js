/**
 * CareerGraph — Graph Explorer JavaScript
 * Uses Cytoscape.js to visualize the student career network.
 */

let cy = null;

// Node color palette by type
const NODE_COLORS = {
    Student: '#6366F1',
    Skill:   '#06B6D4',
    Job:     '#10B981',
    Course:  '#F59E0B',
    Company: '#F43F5E',
    Mentor:  '#A78BFA'
};

const NODE_SHAPES = {
    Student: 'ellipse',
    Skill:   'round-rectangle',
    Job:     'diamond',
    Course:  'round-triangle',
    Company: 'hexagon',
    Mentor:  'star'
};

const NODE_SIZES = {
    Student: 60,
    Skill:   42,
    Job:     50,
    Course:  42,
    Company: 50,
    Mentor:  46
};

/**
 * Loads the graph for the selected student from the REST API.
 */
async function loadGraph() {
    const select = document.getElementById('student-select');
    const studentId = select.value;

    if (!studentId) {
        document.getElementById('graph-status').textContent = 'Please select a student first.';
        return;
    }

    // Update UI state
    document.getElementById('btn-load').disabled = true;
    document.getElementById('cy').style.display = 'none';
    document.getElementById('cy-empty').style.display = 'none';
    document.getElementById('cy-loading').style.display = 'flex';
    document.getElementById('graph-status').textContent = 'Loading graph data...';
    document.getElementById('node-info').style.display = 'none';

    try {
        const resp = await fetch(`/api/graph/students/${encodeURIComponent(studentId)}`);

        if (!resp.ok) {
            throw new Error(`HTTP ${resp.status}: ${resp.statusText}`);
        }

        const data = await resp.json();
        const nodes = data.nodes || [];
        const edges = data.edges || [];

        document.getElementById('cy-loading').style.display = 'none';

        if (nodes.length === 0) {
            document.getElementById('cy-empty').style.display = 'flex';
            document.getElementById('graph-status').textContent = 'No connections found.';
            return;
        }

        document.getElementById('cy').style.display = 'block';
        document.getElementById('graph-status').textContent =
            `Showing ${nodes.length} nodes and ${edges.length} relationships for ${data.centerStudentName}`;

        renderGraph(nodes, edges);

    } catch (err) {
        document.getElementById('cy-loading').style.display = 'none';
        document.getElementById('cy-empty').style.display = 'flex';
        document.getElementById('cy-empty').querySelector('p').textContent = 'Error: ' + err.message;
        document.getElementById('graph-status').textContent = 'Failed to load graph.';
        console.error('Graph load error:', err);
    } finally {
        document.getElementById('btn-load').disabled = false;
    }
}

/**
 * Renders the graph using Cytoscape.js with a polished dark-theme style.
 */
function renderGraph(nodes, edges) {
    // Destroy previous instance
    if (cy) { cy.destroy(); cy = null; }

    // Convert our DTO to Cytoscape elements
    const cyNodes = nodes.map(n => ({
        data: {
            id: n.id,
            label: truncateLabel(n.label, 18),
            fullLabel: n.label,
            type: n.type,
            properties: n.properties || {}
        }
    }));

    // Build a set of valid node IDs
    const nodeIds = new Set(cyNodes.map(n => n.data.id));

    const cyEdges = edges
        .filter(e => nodeIds.has(e.source) && nodeIds.has(e.target))
        .map(e => ({
            data: {
                id: e.id,
                source: e.source,
                target: e.target,
                label: e.label || ''
            }
        }));

    cy = cytoscape({
        container: document.getElementById('cy'),
        elements: { nodes: cyNodes, edges: cyEdges },

        style: [
            {
                selector: 'node',
                style: {
                    'background-color': (ele) => NODE_COLORS[ele.data('type')] || '#64748B',
                    'label': 'data(label)',
                    'width': (ele) => NODE_SIZES[ele.data('type')] || 40,
                    'height': (ele) => NODE_SIZES[ele.data('type')] || 40,
                    'shape': (ele) => NODE_SHAPES[ele.data('type')] || 'ellipse',
                    'color': '#F1F5F9',
                    'font-size': '10px',
                    'font-family': 'Inter, system-ui, sans-serif',
                    'font-weight': '600',
                    'text-valign': 'bottom',
                    'text-halign': 'center',
                    'text-margin-y': 6,
                    'text-background-color': '#0D1625',
                    'text-background-opacity': 0.85,
                    'text-background-padding': '3px',
                    'text-background-shape': 'roundrectangle',
                    'border-width': 2,
                    'border-color': (ele) => NODE_COLORS[ele.data('type')] || '#64748B',
                    'border-opacity': 0.6,
                    'overlay-padding': '6px',
                    'z-index': 10,
                    'transition-property': 'background-color, width, height',
                    'transition-duration': '0.2s'
                }
            },
            {
                selector: 'node:selected',
                style: {
                    'border-width': 4,
                    'border-color': '#FFFFFF',
                    'border-opacity': 0.9,
                    'background-color': (ele) => NODE_COLORS[ele.data('type')] || '#64748B',
                    'width': (ele) => (NODE_SIZES[ele.data('type')] || 40) * 1.3,
                    'height': (ele) => (NODE_SIZES[ele.data('type')] || 40) * 1.3
                }
            },
            {
                selector: 'node:hover',
                style: {
                    'border-width': 3,
                    'border-opacity': 1.0
                }
            },
            {
                selector: 'edge',
                style: {
                    'width': 1.5,
                    'line-color': 'rgba(148,163,184,0.3)',
                    'target-arrow-color': 'rgba(148,163,184,0.5)',
                    'target-arrow-shape': 'triangle',
                    'curve-style': 'bezier',
                    'arrow-scale': 1,
                    'label': 'data(label)',
                    'font-size': '9px',
                    'color': '#64748B',
                    'font-family': 'Inter, system-ui, sans-serif',
                    'text-rotation': 'autorotate',
                    'text-background-color': '#0D1625',
                    'text-background-opacity': 0.8,
                    'text-background-padding': '2px'
                }
            },
            {
                selector: 'edge:selected',
                style: {
                    'line-color': 'rgba(99,102,241,0.8)',
                    'target-arrow-color': 'rgba(99,102,241,0.8)',
                    'width': 3
                }
            }
        ],

        layout: {
            name: 'cose',
            idealEdgeLength: 120,
            nodeOverlap: 20,
            refresh: 20,
            fit: true,
            padding: 40,
            randomize: false,
            componentSpacing: 80,
            nodeRepulsion: 450000,
            edgeElasticity: 100,
            nestingFactor: 5,
            gravity: 80,
            numIter: 1000,
            initialTemp: 200,
            coolingFactor: 0.95,
            minTemp: 1.0
        },

        userZoomingEnabled: true,
        userPanningEnabled: true,
        boxSelectionEnabled: false,
        autoungrabify: false
    });

    // Click to show node details
    cy.on('tap', 'node', (evt) => {
        const node = evt.target;
        showNodeInfo(node.data());
    });

    // Double-click to open profile
    cy.on('dblclick', 'node', (evt) => {
        const node = evt.target;
        const props = node.data('properties') || {};
        if (node.data('type') === 'Student' && props.id) {
            window.location.href = `/students/${encodeURIComponent(props.id)}`;
        }
    });

    // Hover effects
    cy.on('mouseover', 'node', (evt) => {
        evt.target.style('border-opacity', 1);
        document.getElementById('cy').style.cursor = 'pointer';
    });

    cy.on('mouseout', 'node', (evt) => {
        evt.target.style('border-opacity', 0.6);
        document.getElementById('cy').style.cursor = 'default';
    });
}

/**
 * Shows detailed node info in the side panel.
 */
function showNodeInfo(data) {
    const panel = document.getElementById('node-info');
    const title = document.getElementById('node-info-title');
    const body  = document.getElementById('node-info-body');

    const color = NODE_COLORS[data.type] || '#64748B';
    title.innerHTML = `<span style="color:${color};">⬤</span> ${data.fullLabel || data.label} <span style="font-size:12px;color:var(--text-muted);font-weight:400;">[${data.type}]</span>`;

    const props = data.properties || {};
    let html = '<div style="display:grid;grid-template-columns:130px 1fr;gap:6px 16px;margin-top:10px;">';
    for (const [key, val] of Object.entries(props)) {
        if (val !== null && val !== undefined && val !== '') {
            html += `<div style="color:var(--text-muted);font-size:12px;">${camelToTitle(key)}</div>`;
            html += `<div style="color:var(--text-primary);font-size:13px;">${val}</div>`;
        }
    }
    html += '</div>';

    // Action button for students
    if (data.type === 'Student' && props.id) {
        html += `<div style="margin-top:14px;"><a href="/students/${props.id}" class="btn btn-primary btn-sm">View Student Profile →</a></div>`;
    }

    body.innerHTML = html;
    panel.style.display = 'block';
}

/**
 * Resets the Cytoscape view/layout.
 */
function resetLayout() {
    if (!cy) return;
    cy.fit(40);
    cy.center();
}

function truncateLabel(label, maxLen) {
    if (!label) return '';
    return label.length > maxLen ? label.substring(0, maxLen) + '…' : label;
}

function camelToTitle(str) {
    return str.replace(/([A-Z])/g, ' $1')
              .replace(/^./, s => s.toUpperCase());
}

// Enable the load button when student is selected
document.addEventListener('DOMContentLoaded', () => {
    const sel = document.getElementById('student-select');
    if (sel) {
        sel.addEventListener('change', () => {
            document.getElementById('btn-load').disabled = !sel.value;
        });
        if (sel.value) {
            document.getElementById('btn-load').disabled = false;
        }
    }
});
