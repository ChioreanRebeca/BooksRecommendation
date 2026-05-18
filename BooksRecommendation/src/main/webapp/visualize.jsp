<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>RDF Graph Visualization</title>
    <script type="text/javascript" src="https://unpkg.com/vis-network/standalone/umd/vis-network.min.js"></script>
</head>
<body style="font-family: Arial; padding: 20px;">
    <h2>RDF Graph Result</h2>
    <a href="books">Back to Home</a>
    <div id="mynetwork" style="width: 100%; height: 600px; border: 2px solid lightgray; margin-top: 10px; background-color: #f9f9f9;"></div>

    <script type="text/javascript">
        var nodes = new vis.DataSet(<%= request.getAttribute("nodes") %>);
        var edges = new vis.DataSet(<%= request.getAttribute("edges") %>);
        var container = document.getElementById('mynetwork');
        var data = { nodes: nodes, edges: edges };
        var options = {
            nodes: { shape: 'dot', size: 20, font: { size: 16 } },
            edges: { font: { size: 12, align: 'middle' }, arrows: { to: { enabled: true, scaleFactor: 0.5 } } }
        };
        new vis.Network(container, data, options);
    </script>
</body>
</html>