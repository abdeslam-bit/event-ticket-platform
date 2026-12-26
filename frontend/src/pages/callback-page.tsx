import { useEffect } from "react";
import { useAuth } from "react-oidc-context";
import { useNavigate } from "react-router";

const CallbackPage: React.FC = () => {
  const { isLoading, isAuthenticated, error, signinRedirect } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if (isLoading || !isAuthenticated) {
      return;
    }

    const redirectPath = localStorage.getItem("redirectPath") || "/";
    localStorage.removeItem("redirectPath");
    navigate(redirectPath, { replace: true });
  }, [isLoading, isAuthenticated, navigate]);

  if (isLoading) {
    return <p>Completing login...</p>;
  }

  if (error) {
    return (
      <main className="p-4">
        <p role="alert">Login failed: {error.message}</p>
        <button className="mt-4 underline" onClick={() => signinRedirect()}>
          Try logging in again
        </button>
      </main>
    );
  }

  if (!isAuthenticated) {
    return (
      <main className="p-4">
        <p role="alert">Login was not completed.</p>
        <button className="mt-4 underline" onClick={() => signinRedirect()}>
          Try logging in again
        </button>
      </main>
    );
  }

  return <p>Redirecting...</p>;
};

export default CallbackPage;
