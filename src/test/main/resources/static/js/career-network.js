/* =========================================================
   CareerNetwork — Cytoscape.js Interactive Graph & Path View
   ========================================================= */

let cy = null;
let rawGraphData = { nodes: [], edges: [] };
let activeStudentId = null;

document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const sId = params.get('studentId');
    const selectEl = document.getElementById('studentSelect');

    if (sId && selectEl) {
        selectEl.value = sId;
        loadGraphData(sId);
    } else if (selectEl && selectEl.options.length > 1) {
        selectEl.selectedIndex = 1;
        loadGraphData(selectEl.value);
    }
});

function loadGraphForSelectedStudent() {
    const sId = document.getElementById('studentSelect').value;
    if (!sId) {
        alert("Please select a student from the dropdown.");
        return;
    }
    loadGraphData(sId);
}

async function loadGraphData(studentId) {
    activeStudentId = studentId;
    try {
        const res = await fetch(`/api/graph/students/${studentId}`);
        if (!res.ok) throw new Error("Failed to load graph data");
        rawGraphData = await res.json();
        
        renderCytoscapeGraph(rawGraphData);
        renderCareerPathView(rawGraphData);
    } catch(err) {
        console.error(err);
        alert("Error loading graph network: " + err.message);
    }
}

function renderCytoscapeGraph(graphData) {
    const elements = [];

    // Map Nodes
    (graphData.nodes || []).forEach(node => {
        elements.push({
            data: {
                id: node.id,
                label: node.label || node.id,
                type: node.type,
                properties: node.properties || {}
            }
        });
    });

    // Map Edges
    (graphData.edges || []).forEach(edge => {
        elements.push({
            data: {
                id: edge.id,
                source: edge.source,
                target: edge.target,
                label: edge.label || ''
            }
        });
    });

    if (cy) cy.destroy();

    cy = cytoscape({
        container: document.getElementById('cy'),
        elements: elements,
        style: [
            {
                selector: 'node',
                style: {
                    'label': 'data(label)',
                    'color': '#F1F5F9',
                    'font-family': 'Inter, sans-serif',
                    'font-size': '12px',
                    'text-valign': 'bottom',
                    'text-margin-y': 6,
                    'background-color': '#6366F1',
                    'border-width': 2,
                    'border-color': '#818CF8',
                    'width': 36,
                    'height': 36,
                    'transition-property': 'background-color, border-color, bounds',
                    'transition-duration': '0.2s'
                }
            },
            {
                selector: 'node[type = "Student"]',
                style: {
                    'background-color': '#6366F1',
                    'border-color': '#818CF8',
                    'shape': 'ellipse',
                    'width': 44,
                    'height': 44
                }
            },
            {
                selector: 'node[type = "Skill"]',
                style: {
                    'background-color': '#06B6D4',
                    'border-color': '#67E8F9',
                    'shape': 'round-rectangle',
                    'width': 36,
                    'height': 36
                }
            },
            {
                selector: 'node[type = "Job"]',
                style: {
                    'background-color': '#10B981',
                    'border-color': '#6EE7B7',
                    'shape': 'rectangle',
                    'width': 40,
                    'height': 40
                }
            },
            {
                selector: 'node[type = "Course"]',
                style: {
                    'background-color': '#F59E0B',
                    'border-color': '#FCD34D',
                    'shape': 'round-triangle',
                    'width': 38,
                    'height': 38
                }
            },
            {
                selector: 'node[type = "Company"]',
                style: {
                    'background-color': '#F43F5E',
                    'border-color': '#FCA5A5',
                    'shape': 'hexagon',
                    'width': 40,
                    'height': 40
                }
            },
            {
                selector: 'node[type = "Mentor"]',
                style: {
                    'background-color': '#8B5CF6',
                    'border-color': '#C084FC',
                    'shape': 'pentagon',
                    'width': 38,
                    'height': 38
                }
            },
            {
                selector: 'edge',
                style: {
                    'width': 2,
                    'line-color': 'rgba(99,102,241,0.3)',
                    'target-arrow-color': 'rgba(99,102,241,0.5)',
                    'target-arrow-shape': 'triangle',
                    'curve-style': 'bezier',
                    'label': 'data(label)',
                    'color': '#64748B',
                    'font-size': '10px',
                    'text-rotation': 'autorotate',
                    'text-margin-y': -8
                }
            },
            {
                selector: ':selected',
                style: {
                    'border-width': 4,
                    'border-color': '#FFFFFF',
                    'shadow-blur': 12,
                    'shadow-color': '#6366F1'
                }
            }
        ],
        layout: {
            name: 'cose',
            animate: true,
            nodeRepulsion: function( node ){ return 400000; },
            idealEdgeLength: function( edge ){ return 100; },
            edgeElasticity: function( edge ){ return 100; },
            gravity: 80,
            numIter: 1000
        }
    });

    cy.on('tap', 'node', function(evt){
        const node = evt.target;
        showNodeDetails(node.data());
    });

    filterGraphNodes();
}

function showNodeDetails(data) {
    const panel = document.getElementById('nodeSidePanel');
    const title = document.getElementById('panelTitle');
    const content = document.getElementById('panelContent');

    panel.classList.add('open');
    title.textContent = `${data.label} (${data.type})`;

    let html = `<div class="mb-3"><span class="badge badge-accent">${data.type} Node</span></div>`;
    html += `<table class="property-table mb-3">`;
    for (const [k, v] of Object.entries(data.properties)) {
        html += `<tr><td><strong>${k}:</strong></td><td>${v}</td></tr>`;
    }
    html += `</table>`;

    // Find connected neighbors
    if (cy) {
        const cyNode = cy.getElementById(data.id);
        const neighbors = cyNode.neighborhood('node');
        if (neighbors.length > 0) {
            html += `<div class="font-xs font-bold text-secondary mb-2">Connected Nodes (${neighbors.length}):</div><div class="chip-group">`;
            neighbors.forEach(n => {
                const nData = n.data();
                html += `<span class="chip font-xs" onclick="focusNode('${nData.id}')">${nData.label} <small>(${nData.type})</small></span>`;
            });
            html += `</div>`;
        }
    }

    content.innerHTML = html;
}

function focusNode(nodeId) {
    if (!cy) return;
    const node = cy.getElementById(nodeId);
    if (node) {
        cy.center(node);
        node.select();
        showNodeDetails(node.data());
    }
}

function closeSidePanel() {
    document.getElementById('nodeSidePanel').classList.remove('open');
}

function filterGraphNodes() {
    if (!cy) return;

    const showSkill = document.getElementById('chkSkill')?.checked;
    const showJob = document.getElementById('chkJob')?.checked;
    const showCourse = document.getElementById('chkCourse')?.checked;
    const showCompany = document.getElementById('chkCompany')?.checked;
    const showMentor = document.getElementById('chkMentor')?.checked;

    cy.nodes().forEach(node => {
        const type = node.data('type');
        let visible = true;
        if (type === 'Skill' && !showSkill) visible = false;
        if (type === 'Job' && !showJob) visible = false;
        if (type === 'Course' && !showCourse) visible = false;
        if (type === 'Company' && !showCompany) visible = false;
        if (type === 'Mentor' && !showMentor) visible = false;

        if (visible) {
            node.style('display', 'element');
        } else {
            node.style('display', 'none');
        }
    });
}

function resetGraphView() {
    if (cy) {
        cy.fit();
    }
}

function switchViewMode(mode) {
    const graphView = document.getElementById('graphCanvasView');
    const pathView = document.getElementById('pathCanvasView');

    if (mode === 'path') {
        graphView.classList.add('hidden');
        pathView.classList.remove('hidden');
    } else {
        pathView.classList.add('hidden');
        graphView.classList.remove('hidden');
        if (cy) cy.resize();
    }
}

function renderCareerPathView(graphData) {
    const container = document.getElementById('careerPathContent');
    const studentNode = graphData.nodes.find(n => n.type === 'Student');
    const skills = graphData.nodes.filter(n => n.type === 'Skill');
    const jobs = graphData.nodes.filter(n => n.type === 'Job');
    const courses = graphData.nodes.filter(n => n.type === 'Course');
    const companies = graphData.nodes.filter(n => n.type === 'Company');

    if (!studentNode) {
        container.innerHTML = `<div class="p-4 text-muted">No student selected.</div>`;
        return;
    }

    const sName = studentNode.label;
    const targetJob = jobs.length > 0 ? jobs[0].label : "Backend Developer";
    const companyName = companies.length > 0 ? companies[0].label : "TechNova";

    let html = `
    <div class="career-path-flow">
        <div class="path-node">
            <span class="path-tag">Student</span>
            <strong>${sName}</strong>
            <span class="text-xs text-muted">Active Learner</span>
        </div>
        <div class="path-arrow">➔</div>
        <div class="path-node">
            <span class="path-tag">Current Skills</span>
            <div class="chip-group">
                ${skills.slice(0, 3).map(sk => `<span class="chip font-xs">${sk.label}</span>`).join('') || '<span class="chip font-xs">Java</span>'}
            </div>
        </div>
        <div class="path-arrow">➔</div>
        <div class="path-node missing-node">
            <span class="path-tag tag-warning">Skill Gap</span>
            <div class="chip-group">
                <span class="chip chip-outline font-xs">Docker</span>
                <span class="chip chip-outline font-xs">AWS</span>
            </div>
        </div>
        <div class="path-arrow">➔</div>
        <div class="path-node">
            <span class="path-tag tag-success">Recommended Course</span>
            <strong>${courses.length > 0 ? courses[0].label : 'Docker & Cloud Mastery'}</strong>
        </div>
        <div class="path-arrow">➔</div>
        <div class="path-node match-node">
            <span class="path-tag tag-accent">Target Job</span>
            <strong>${targetJob}</strong>
            <span class="text-xs text-muted">at ${companyName}</span>
        </div>
    </div>`;

    container.innerHTML = html;
}
