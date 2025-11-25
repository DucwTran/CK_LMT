<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Login - PDF Converter</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: "Inter", sans-serif;
        }

        body {
            background: linear-gradient(135deg, #f5f7fa, #e6efff);
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .wrapper {
            width: 100%;
            max-width: 420px;
            text-align: center;
        }

        /* Header style giống PDFfiller */
        .logo {
            font-size: 2rem;
            font-weight: 800;
            margin-bottom: 1.5rem;
            color: #2d3648;
        }

        .card {
            background: #ffffff;
            padding: 2.5rem 2rem;
            border-radius: 1.2rem;
            box-shadow: 0 15px 35px rgba(0,0,0,0.08);
            border: 1px solid #e5e7eb;
        }

        h2 {
            font-size: 1.75rem;
            font-weight: 700;
            margin-bottom: 1.5rem;
            color: #2d3648;
        }

        .form-group {
            text-align: left;
            margin-bottom: 1.2rem;
        }

        .form-group label {
            font-size: 0.95rem;
            font-weight: 500;
            color: #4b5563;
        }

        input {
            width: 100%;
            padding: 0.9rem 1rem;
            margin-top: 0.4rem;
            background: #f9fafb;
            border: 1px solid #cbd5e1;
            border-radius: 0.6rem;
            font-size: 1rem;
            transition: 0.2s;
        }

        input:focus {
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
            outline: none;
        }

        button {
            width: 100%;
            background: #2563eb;
            border: none;
            padding: 0.9rem;
            color: white;
            font-size: 1.05rem;
            border-radius: 0.6rem;
            cursor: pointer;
            font-weight: 600;
            margin-top: 0.5rem;
            transition: 0.25s;
        }

        button:hover {
            background: #1d4ed8;
        }

        .link {
            margin-top: 1rem;
            font-size: 0.95rem;
            color: #4b5563;
        }

        .link a {
            color: #2563eb;
            text-decoration: none;
            font-weight: 600;
        }

        .alert {
            margin-bottom: 1rem;
            padding: 0.75rem;
            border-radius: 0.6rem;
            font-size: 0.9rem;
            text-align: left;
        }

        .error { background: #fee2e2; color: #b91c1c; border: 1px solid #fecaca; }
        .success { background: #dcfce7; color: #15803d; border: 1px solid #bbf7d0; }
    </style>
</head>

<body>
    <div class="wrapper">

        <div class="logo">PDF Converter</div>

        <div class="card">
            <h2>Sign In</h2>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert error"><%= request.getAttribute("error") %></div>
            <% } %>

            <% if (request.getParameter("registered") != null) { %>
                <div class="alert success">Registration successful! Please login.</div>
            <% } %>

            <form action="auth" method="post">
                <input type="hidden" name="action" value="login">

                <div class="form-group">
                    <label>Username</label>
                    <input type="text" name="username" required>
                </div>

                <div class="form-group">
                    <label>Password</label>
                    <input type="password" name="password" required>
                </div>

                <button type="submit">Login</button>
            </form>

            <div class="link">
                Don’t have an account?
                <a href="register.jsp">Create one</a>
            </div>
        </div>
    </div>
</body>
</html>
