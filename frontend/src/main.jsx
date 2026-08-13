import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App.jsx';
import { AuthProvider } from 'react-oidc-context';

// Vía nginx (o el proxy de Vite en dev), /auth se reenvía al auth-server.
// Usamos window.location.origin para que funcione igual en local, Docker y Railway.
const AUTH_BASE = `${window.location.origin}/auth`;

const oidcConfig = {
  authority: AUTH_BASE,
  client_id: "react-client", // El ID que registramos en SecurityConfig
  redirect_uri: `${window.location.origin}/callback`, // A donde regresa después del login
  response_type: "code", // Indica que usamos Authorization Code Flow
  scope: "openid profile",
  post_logout_redirect_uri: `${window.location.origin}/`,
  // Metadata explícito en vez de OIDC discovery: el issuer real del auth-server
  // (AUTH_ISSUER_URI, típicamente el hostname interno de Docker) no coincide con
  // AUTH_BASE (la URL pública vista por el navegador), así que evitamos que
  // oidc-client-ts valide el discovery document contra `authority`.
  metadata: {
    issuer: AUTH_BASE,
    authorization_endpoint: `${AUTH_BASE}/oauth2/authorize`,
    token_endpoint: `${AUTH_BASE}/oauth2/token`,
    jwks_uri: `${AUTH_BASE}/oauth2/jwks`,
    end_session_endpoint: `${AUTH_BASE}/connect/logout`,
  },
  // Configuraciones extra para evitar problemas con http en localhost
  onSigninCallback: (_user) => {
    window.history.replaceState({}, document.title, window.location.pathname);
  }
};

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <AuthProvider {...oidcConfig}>
      <App />
    </AuthProvider>
  </React.StrictMode>,
);