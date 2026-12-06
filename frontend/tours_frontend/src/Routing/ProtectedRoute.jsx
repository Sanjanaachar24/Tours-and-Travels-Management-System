
import { jwtDecode } from "jwt-decode";
import React from "react";
import { Navigate } from "react-router-dom";

const ProtectedRoute = ({
  element: Component,
  loginPath,
  role = "ROLE_CUSTOMER",
}) => {
  const token = localStorage.getItem("token");

  if (!token) {
    return <Navigate to={loginPath} replace />;
  }

  try {
    const decodedToken = jwtDecode(token);

    // Check token expiration
    if (!decodedToken.exp || decodedToken.exp <= Date.now() / 1000) {
      localStorage.removeItem("token");
      return <Navigate to={loginPath} replace />;
    }

    // Check user role
    if (decodedToken.role !== role) {
      return <Navigate to={loginPath} replace />;
    }

    return <Component />;

  } catch (error) {
    console.error("Invalid JWT:", error);
    localStorage.removeItem("token");
    return <Navigate to={loginPath} replace />;
  }
};

export default ProtectedRoute;
