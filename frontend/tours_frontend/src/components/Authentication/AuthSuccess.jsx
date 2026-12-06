
import { jwtDecode } from "jwt-decode";
import { useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";

const AuthSuccess = () => {
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    const queryParams = new URLSearchParams(location.search);
    const token = queryParams.get("token");

    if (!token) {
      navigate("/");
      return;
    }

    try {
      localStorage.setItem("token", token);

      const decodedToken = jwtDecode(token);

      if (decodedToken.role === "ROLE_CUSTOMER") {
        navigate("/user/dashboard");
      } else if (decodedToken.role === "ROLE_ADMIN") {
        navigate("/admin/dashboard");
      } else {
        localStorage.removeItem("token");
        navigate("/");
      }
    } catch (error) {
      console.error("Authentication error:", error);
      localStorage.removeItem("token");
      navigate("/");
    }
  }, [location.search, navigate]);

  return <div>Processing Authentication from Google...</div>;
};

export default AuthSuccess;
