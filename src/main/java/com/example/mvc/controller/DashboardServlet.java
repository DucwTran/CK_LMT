package com.example.mvc.controller;

import com.example.mvc.dao.RequestDAO;
import com.example.mvc.model.ConversionRequest;
import com.example.mvc.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private RequestDAO requestDAO;

    public void init() {
        requestDAO = new RequestDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        List<ConversionRequest> requests = requestDAO.getRequestsByUserId(user.getId());
        
        request.setAttribute("requests", requests);
        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }
}
