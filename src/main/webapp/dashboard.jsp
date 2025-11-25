<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.example.mvc.model.ConversionRequest" %>
<%@ page import="com.example.mvc.model.User" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - PDF Converter</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: "Inter", sans-serif;
        }

        body {
            background: linear-gradient(135deg, #f5f7fa, #e6efff);
            min-height: 100vh;
            padding: 2rem 1rem;
        }

        .container {
            max-width: 1200px;
            margin: 0 auto;
        }

        /* Header với logo */
        .top-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2rem;
        }

        .logo {
            font-size: 1.75rem;
            font-weight: 800;
            color: #2d3648;
        }

        .user-section {
            display: flex;
            align-items: center;
            gap: 1rem;
        }

        .user-name {
            font-weight: 600;
            color: #2d3648;
            font-size: 0.95rem;
        }

        .btn-logout {
            padding: 0.6rem 1.2rem;
            background: #ffffff;
            border: 1px solid #cbd5e1;
            border-radius: 0.6rem;
            color: #4b5563;
            font-size: 0.9rem;
            font-weight: 500;
            cursor: pointer;
            transition: 0.2s;
            text-decoration: none;
            display: inline-block;
        }

        .btn-logout:hover {
            background: #f9fafb;
            border-color: #94a3b8;
            text-decoration: none;
        }

        /* Card chính */
        .card {
            background: #ffffff;
            padding: 2rem;
            border-radius: 1.2rem;
            box-shadow: 0 15px 35px rgba(0,0,0,0.08);
            border: 1px solid #e5e7eb;
            margin-bottom: 1.5rem;
        }

        .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2rem;
            padding-bottom: 1.5rem;
            border-bottom: 1px solid #e5e7eb;
        }

        .card-header h2 {
            font-size: 1.5rem;
            font-weight: 700;
            color: #2d3648;
        }

        .btn-primary {
            padding: 0.75rem 1.5rem;
            background: #2563eb;
            border: none;
            border-radius: 0.6rem;
            color: white;
            font-size: 0.95rem;
            font-weight: 600;
            cursor: pointer;
            transition: 0.25s;
            text-decoration: none;
            display: inline-block;
        }

        .btn-primary:hover {
            background: #1d4ed8;
            text-decoration: none;
        }

        /* Alert */
        .alert {
            padding: 0.9rem 1rem;
            border-radius: 0.6rem;
            font-size: 0.9rem;
            margin-bottom: 1.5rem;
            background: #dcfce7;
            color: #15803d;
            border: 1px solid #bbf7d0;
        }

        /* Table */
        table {
            width: 100%;
            border-collapse: collapse;
        }

        thead {
            background: #f9fafb;
        }

        th {
            padding: 0.9rem 1rem;
            text-align: left;
            font-weight: 600;
            font-size: 0.85rem;
            color: #4b5563;
            text-transform: uppercase;
            letter-spacing: 0.03em;
            border-bottom: 1px solid #e5e7eb;
        }

        td {
            padding: 1rem;
            border-bottom: 1px solid #f1f5f9;
            color: #2d3648;
            font-size: 0.95rem;
        }

        tbody tr {
            transition: 0.15s;
        }

        tbody tr:hover {
            background: #f9fafb;
        }

        tbody tr:last-child td {
            border-bottom: none;
        }

        /* Status badges */
        .status-badge {
            display: inline-block;
            padding: 0.35rem 0.8rem;
            border-radius: 9999px;
            font-size: 0.75rem;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.02em;
        }

        .status-PENDING {
            background: #fef3c7;
            color: #d97706;
        }

        .status-PROCESSING {
            background: #dbeafe;
            color: #2563eb;
        }

        .status-COMPLETED {
            background: #dcfce7;
            color: #16a34a;
        }

        .status-FAILED {
            background: #fee2e2;
            color: #dc2626;
        }

        /* Download link */
        .download-link {
            color: #2563eb;
            font-weight: 600;
            text-decoration: none;
            font-size: 0.9rem;
            transition: 0.2s;
        }

        .download-link:hover {
            color: #1d4ed8;
            text-decoration: underline;
        }

        /* Empty state */
        .empty-state {
            text-align: center;
            padding: 4rem 2rem;
            color: #64748b;
        }

        .empty-state-icon {
            font-size: 3rem;
            margin-bottom: 1rem;
            opacity: 0.3;
        }

        .empty-state p {
            font-size: 1rem;
            margin-bottom: 1.5rem;
        }

        /* Date styling */
        .date-text {
            color: #64748b;
            font-size: 0.85rem;
        }

        /* ID styling */
        .id-text {
            color: #64748b;
            font-weight: 500;
        }

        /* Responsive */
        @media (max-width: 768px) {
            body {
                padding: 1rem 0.5rem;
            }

            .top-header {
                flex-direction: column;
                gap: 1rem;
                align-items: flex-start;
            }

            .card {
                padding: 1.5rem 1rem;
                overflow-x: auto;
            }

            .card-header {
                flex-direction: column;
                align-items: flex-start;
                gap: 1rem;
            }

            table {
                min-width: 600px;
            }
        }
    </style>
    <meta http-equiv="refresh" content="10">
</head>
<body>
    <div class="container">
        <!-- Top Header -->
        <div class="top-header">
            <div class="logo">PDF Converter</div>
            <div class="user-section">
                <span class="user-name">Welcome, <%= ((User)session.getAttribute("user")).getFullName() %></span>
                <a href="auth?action=logout" class="btn-logout">Logout</a>
            </div>
        </div>

        <!-- Success Alert -->
        <% if (request.getParameter("uploaded") != null) { %>
            <div class="alert">
                ✓ File uploaded successfully! It has been added to the queue.
            </div>
        <% } %>

        <!-- Main Card -->
        <div class="card">
            <div class="card-header">
                <h2>My Conversions</h2>
                <a href="upload" class="btn-primary">+ New Conversion</a>
            </div>

            <!-- Table -->
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Filename</th>
                        <th>Status</th>
                        <th>Result</th>
                        <th>Date</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        List<ConversionRequest> requests = (List<ConversionRequest>) request.getAttribute("requests");
                        if (requests != null && !requests.isEmpty()) {
                            for (ConversionRequest req : requests) {
                    %>
                    <tr>
                        <td><span class="id-text">#<%= req.getId() %></span></td>
                        <td><strong><%= req.getFilename() %></strong></td>
                        <td>
                            <span class="status-badge status-<%= req.getStatus() %>">
                                <%= req.getStatus() %>
                            </span>
                        </td>
                        <td>
                            <% if ("COMPLETED".equals(req.getStatus())) { %>
                                <!-- DEBUG: Path = <%= req.getResultPath() %> -->
                                <a href="download?file=<%= req.getResultPath() %>" class="download-link">↓ Download</a>
                                <br><small style="color: #94a3b8; font-size: 0.75rem;">Path: <%= req.getResultPath() %></small>
                            <% } else { %>
                                <span class="date-text">-</span>
                            <% } %>
                        </td>
                        <td><span class="date-text"><%= req.getCreatedAt() %></span></td>
                    </tr>
                    <%
                            }
                        } else {
                    %>
                    <tr>
                        <td colspan="5">
                            <div class="empty-state">
                                <div class="empty-state-icon">📄</div>
                                <p>No conversion requests found.</p>
                                <a href="upload" class="btn-primary">Upload Your First File</a>
                            </div>
                        </td>
                    </tr>
                    <%
                        }
                    %>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>