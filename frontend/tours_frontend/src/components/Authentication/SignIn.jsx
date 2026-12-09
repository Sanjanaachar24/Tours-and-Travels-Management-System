
import React, { useState, useEffect } from "react";
import {
  Eye,
  EyeOff,
  LogIn,
  Moon,
  Sun,
  Loader2,
} from "lucide-react";

import googleIMg from "../../assets/Images/Google.svg.webp";
import { Link, useNavigate } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import { userLogin } from "../../Redux/API/API";
import { jwtDecode } from "jwt-decode";
import { toast } from "sonner";

const SignIn = () => {
  const [darkMode, setDarkMode] = useState(false);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [connectingMessage, setConnectingMessage] = useState(false);

  const dispatch = useDispatch();
  const navigate = useNavigate();

  const { loading } = useSelector((state) => state.user);

  // Show a helpful message if login takes more than 2.5 seconds
  useEffect(() => {
    let timer;

    if (loading) {
      setConnectingMessage(false);

      timer = setTimeout(() => {
        setConnectingMessage(true);
      }, 2500);
    } else {
      setConnectingMessage(false);
    }

    return () => clearTimeout(timer);
  }, [loading]);

  const toggle = () => {
    setDarkMode(!darkMode);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (loading) return;

    const credentials = {
      email,
      password,
    };

    try {
      const result = await dispatch(userLogin(credentials));

      if (!result.payload?.data || result.error) {
        toast.error("Invalid email or password. Please try again!");
        setPassword("");
        return;
      }

      const newToken = result.payload.data;

      // Decode the newly generated token
      const decodedToken = jwtDecode(newToken);
      const role = decodedToken.role;

      // Store the new token
      localStorage.setItem("token", newToken);

      toast.success("Login successful!");

      if (role === "ROLE_ADMIN") {
        navigate("/admin/dashboard");
      } else if (role === "ROLE_CUSTOMER") {
        navigate("/user/dashboard");
      } else {
        localStorage.removeItem("token");
        toast.error("Invalid user role.");
      }

    } catch (error) {
      console.error("Login error:", error);
      toast.error("Unable to login. Please try again.");
      setPassword("");
    }
  };

  const googleLogin = () => {
    if (loading) return;

    window.location.href =
      "https://tours-and-travels-management-system-haa1.onrender.com/oauth2/authorization/google";
  };

  return (
    <>
      <div className={darkMode ? "dark" : ""}>
        <div className="flex flex-col justify-center flex-1 min-h-screen px-6 py-8 lg:px-8 dark:bg-slate-900">

          <div className="sm:mx-auto sm:w-full sm:max-w-sm">
            {darkMode ? (
              <LogIn className="m-auto text-white size-14" />
            ) : (
              <LogIn className="m-auto size-14" />
            )}

            <h2 className="mt-5 text-2xl font-bold leading-9 tracking-tight text-center text-gray-900 dark:text-slate-200">
              Sign in to your account
            </h2>
          </div>

          <div className="mt-10 sm:mx-auto sm:w-full sm:max-w-sm">
            <form
              action="#"
              method="POST"
              className="space-y-6"
              onSubmit={handleSubmit}
            >
              <div>
                <label
                  htmlFor="email"
                  className="block text-sm font-medium leading-6 text-gray-900 dark:text-slate-200"
                >
                  Email
                </label>

                <div className="mt-2">
                  <input
                    id="email"
                    name="email"
                    type="email"
                    required
                    autoComplete="email"
                    placeholder="enter your email"
                    value={email}
                    disabled={loading}
                    onChange={(e) => setEmail(e.target.value)}
                    className="block w-full mt-1 rounded-md disabled:opacity-60"
                  />
                </div>
              </div>

              <div>
                <label
                  htmlFor="password"
                  className="block text-sm font-medium leading-6 text-gray-900 dark:text-slate-200"
                >
                  Password
                </label>

                <div className="relative mt-2">
                  <input
                    id="password"
                    name="password"
                    type={showPassword ? "text" : "password"}
                    required
                    autoComplete="current-password"
                    value={password}
                    disabled={loading}
                    onChange={(e) => setPassword(e.target.value)}
                    className="block w-full mt-1 rounded-md disabled:opacity-60"
                  />

                  <button
                    type="button"
                    disabled={loading}
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute inset-y-0 right-0 flex items-center pr-3"
                  >
                    {showPassword ? (
                      <EyeOff className="w-5 h-5 text-gray-500" />
                    ) : (
                      <Eye className="w-5 h-5 text-gray-500" />
                    )}
                  </button>
                </div>
              </div>

              <div>
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full py-2 text-white bg-indigo-600 rounded-md shadow-sm hover:bg-indigo-500 disabled:opacity-70 disabled:cursor-not-allowed flex items-center justify-center gap-2"
                >
                  {loading ? (
                    <>
                      <Loader2 className="w-5 h-5 animate-spin" />
                      Signing you in...
                    </>
                  ) : (
                    "Sign in"
                  )}
                </button>

                {loading && connectingMessage && (
                  <p
                    className="mt-3 text-sm text-center text-indigo-600 dark:text-indigo-300"
                    role="status"
                    aria-live="polite"
                  >
                    Connecting to the server. This may take a moment.
                    Please wait...
                  </p>
                )}
              </div>
            </form>

            <p className="mt-6 text-sm text-center text-gray-500">
              Not a member?{" "}
              <Link
                to="/SignUp"
                className="font-semibold leading-6 text-indigo-600 hover:text-indigo-500 dark:text-indigo-400 dark:hover:text-indigo-300"
              >
                Sign Up
              </Link>
            </p>

            <p className="mt-3 text-sm text-center text-gray-900 dark:text-white">
              or continue with
            </p>

            <button
              type="button"
              disabled={loading}
              onClick={googleLogin}
              className="mt-3 flex items-center w-40 m-auto justify-center rounded-md px-3 py-1.5 text-sm font-semibold leading-6 dark:text-white text-black border border-slate-400 shadow-sm hover:bg-slate-100 dark:hover:bg-slate-950 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600 disabled:opacity-60"
            >
              <img
                src={googleIMg}
                alt="Google"
                className="mr-2 size-4"
              />
              Google
            </button>
          </div>
        </div>

        <div className="absolute top-5 right-5 md:right-12">
          <button
            type="button"
            className={
              darkMode
                ? "border border-white size-8 rounded-lg flex items-center justify-center shadow-lg"
                : "border border-black size-8 rounded-lg flex items-center justify-center shadow-lg"
            }
            onClick={toggle}
          >
            {darkMode ? (
              <Moon className="text-white" />
            ) : (
              <Sun />
            )}
          </button>
        </div>
      </div>
    </>
  );
};

export default SignIn;
