import React, { useState, useEffect } from "react";
import { useAuth } from "react-oidc-context";
import axios from "axios";

// 1. Instancia global de Axios apuntando al API Gateway.
// Ruta relativa: nginx (o el proxy de Vite en dev) reenvía /api al gateway,
// así funciona igual detrás de Docker Compose o Railway sin CORS.
const api = axios.create({
  baseURL: "",
});

function App() {
  const auth = useAuth();
  
  // Estados para las listas de datos
  const [entitiesA, setEntitiesA] = useState([]);
  const [entitiesB, setEntitiesB] = useState([]);
  
  // Estados para los formularios
  const [nombreA, setNombreA] = useState("");
  const [nombreB, setNombreB] = useState("");
  const [selectedEntityB, setSelectedEntityB] = useState("");
  const [selectedEntityA, setSelectedEntityA] = useState("");
  
  const [mensaje, setMensaje] = useState({ texto: "", tipo: "" });

  // 2. Configuración del Interceptor (Inyecta el Token en cada petición)
  useEffect(() => {
    const interceptor = api.interceptors.request.use((config) => {
      if (auth.user?.access_token) {
        config.headers.Authorization = `Bearer ${auth.user.access_token}`;
      }
      return config;
    });
    // Limpieza del interceptor
    return () => api.interceptors.request.eject(interceptor);
  }, [auth.user]);

  // 3. Funciones para obtener datos (GET)
  const fetchData = async () => {
    try {
      const [resA, resB] = await Promise.all([
        api.get("/api/entity-a"),
        api.get("/api/entity-b")
      ]);
      setEntitiesA(resA.data);
      setEntitiesB(resB.data);
    } catch (error) {
      mostrarMensaje("Error al cargar los datos. Revisa la consola.", "error");
      console.error(error);
    }
  };

  // Cargar datos automáticamente cuando el usuario inicia sesión
  useEffect(() => {
    if (auth.isAuthenticated) {
      fetchData();
    }
  }, [auth.isAuthenticated]);

  // 4. Funciones para crear y asociar (POST)
  const handleCrearEntityA = async (e) => {
    e.preventDefault();
    try {
      await api.post("/api/entity-a", { nombreA });
      setNombreA("");
      fetchData();
      mostrarMensaje("Entity A creada con éxito", "exito");
    } catch (error) {
      mostrarMensaje("Error al crear Entity A", "error");
    }
  };

  const handleCrearEntityB = async (e) => {
    e.preventDefault();
    try {
      await api.post("/api/entity-b", { nombreB });
      setNombreB("");
      fetchData();
      mostrarMensaje("Entity B creada con éxito", "exito");
    } catch (error) {
      mostrarMensaje("Error al crear Entity B", "error");
    }
  };

  const handleAsociar = async (e) => {
    e.preventDefault();
    if (!selectedEntityB || !selectedEntityA) {
      mostrarMensaje("Selecciona ambas entidades", "error");
      return;
    }
    try {
      // Usamos el endpoint especial que definiste en EntityBController
      await api.post(`/api/entity-b/${selectedEntityB}/entity-a`, {
        entityAId: parseInt(selectedEntityA)
      });
      setSelectedEntityB("");
      setSelectedEntityA("");
      fetchData();
      mostrarMensaje("Asociación exitosa", "exito");
    } catch (error) {
      mostrarMensaje("Error al asociar las entidades", "error");
    }
  };

  const mostrarMensaje = (texto, tipo) => {
    setMensaje({ texto, tipo });
    setTimeout(() => setMensaje({ texto: "", tipo: "" }), 3000);
  };

  // --- RENDERIZADO DE LA INTERFAZ ---

  if (auth.isLoading) {
    return <div style={styles.loading}>Cargando estado de autenticación...</div>;
  }

  if (!auth.isAuthenticated) {
    return (
      <div style={styles.containerCenter}>
        <h1>Sistema de Microservicios Seguro</h1>
        <p>Debes iniciar sesión para acceder al dashboard.</p>
        <button style={styles.btnPrimary} onClick={() => void auth.signinRedirect()}>
          Iniciar Sesión Seguro (OIDC)
        </button>
      </div>
    );
  }

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <h2>Dashboard Zero Trust</h2>
        <div>
          <span style={{ marginRight: "1rem" }}>Hola, <b>{auth.user?.profile.sub}</b></span>
          <button style={styles.btnDanger} onClick={() => void auth.signoutRedirect()}>
            Cerrar Sesión
          </button>
        </div>
      </header>

      {mensaje.texto && (
        <div style={mensaje.tipo === "error" ? styles.alertError : styles.alertSuccess}>
          {mensaje.texto}
        </div>
      )}

      <div style={styles.grid}>
        {/* PANEL: ENTITY A */}
        <div style={styles.card}>
          <h3>Gestión de Entity A</h3>
          <form onSubmit={handleCrearEntityA} style={styles.form}>
            <input
              type="text"
              placeholder="Nombre A"
              value={nombreA}
              onChange={(e) => setNombreA(e.target.value)}
              required
              style={styles.input}
            />
            <button type="submit" style={styles.btnSecondary}>Crear Entity A</button>
          </form>
          <ul style={styles.list}>
            {entitiesA.map(a => (
              <li key={a.id} style={styles.listItem}>ID: {a.id} - {a.nombreA}</li>
            ))}
          </ul>
        </div>

        {/* PANEL: ENTITY B */}
        <div style={styles.card}>
          <h3>Gestión de Entity B</h3>
          <form onSubmit={handleCrearEntityB} style={styles.form}>
            <input
              type="text"
              placeholder="Nombre B"
              value={nombreB}
              onChange={(e) => setNombreB(e.target.value)}
              required
              style={styles.input}
            />
            <button type="submit" style={styles.btnSecondary}>Crear Entity B</button>
          </form>
          <ul style={styles.list}>
            {entitiesB.map(b => (
              <li key={b.id} style={styles.listItem}>
                <strong>ID: {b.id} - {b.nombreB}</strong>
                {/* Asumimos que el backend devuelve listaConEntityA si está poblado, o ajusta según tu DTO */}
                <span style={{ fontSize: "0.85em", color: "#666", display: "block" }}>
                  Vinculados a A: {b.nombreA || "Ninguno"}
                </span>
              </li>
            ))}
          </ul>
        </div>

        {/* PANEL: ASOCIACIÓN */}
        <div style={styles.card}>
          <h3>Vincular Entidades</h3>
          <p style={{ fontSize: "0.9em", color: "#555" }}>Asigna un registro de Entity A a un Entity B</p>
          <form onSubmit={handleAsociar} style={styles.form}>
            <select 
              value={selectedEntityB} 
              onChange={(e) => setSelectedEntityB(e.target.value)}
              style={styles.input}
            >
              <option value="">-- Selecciona Entity B --</option>
              {entitiesB.map(b => <option key={b.id} value={b.id}>{b.nombreB}</option>)}
            </select>

            <select 
              value={selectedEntityA} 
              onChange={(e) => setSelectedEntityA(e.target.value)}
              style={styles.input}
            >
              <option value="">-- Selecciona Entity A --</option>
              {entitiesA.map(a => <option key={a.id} value={a.id}>{a.nombreA}</option>)}
            </select>

            <button type="submit" style={styles.btnPrimary}>Asociar</button>
          </form>
        </div>
      </div>
    </div>
  );
}

// Estilos básicos en línea para que se vea presentable sin necesidad de CSS externo
const styles = {
  containerCenter: { display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", height: "100vh", fontFamily: "sans-serif" },
  loading: { display: "flex", justifyContent: "center", marginTop: "2rem", fontFamily: "sans-serif" },
  container: { padding: "2rem", fontFamily: "sans-serif", maxWidth: "1200px", margin: "0 auto" },
  header: { display: "flex", justifyContent: "space-between", alignItems: "center", borderBottom: "2px solid #eee", paddingBottom: "1rem", marginBottom: "2rem" },
  grid: { display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(300px, 1fr))", gap: "2rem" },
  card: { border: "1px solid #ddd", borderRadius: "8px", padding: "1.5rem", boxShadow: "0 4px 6px rgba(0,0,0,0.05)" },
  form: { display: "flex", flexDirection: "column", gap: "1rem", marginBottom: "1.5rem" },
  input: { padding: "0.5rem", borderRadius: "4px", border: "1px solid #ccc", fontSize: "1rem" },
  btnPrimary: { padding: "0.7rem", backgroundColor: "#0056b3", color: "white", border: "none", borderRadius: "4px", cursor: "pointer", fontWeight: "bold" },
  btnSecondary: { padding: "0.5rem", backgroundColor: "#28a745", color: "white", border: "none", borderRadius: "4px", cursor: "pointer" },
  btnDanger: { padding: "0.5rem 1rem", backgroundColor: "#dc3545", color: "white", border: "none", borderRadius: "4px", cursor: "pointer" },
  list: { listStyleType: "none", padding: 0, margin: 0, maxHeight: "200px", overflowY: "auto" },
  listItem: { padding: "0.5rem", borderBottom: "1px solid #eee", backgroundColor: "#fafafa", marginBottom: "4px", borderRadius: "4px" },
  alertSuccess: { padding: "1rem", backgroundColor: "#d4edda", color: "#155724", borderRadius: "4px", marginBottom: "1rem", textAlign: "center" },
  alertError: { padding: "1rem", backgroundColor: "#f8d7da", color: "#721c24", borderRadius: "4px", marginBottom: "1rem", textAlign: "center" }
};

export default App;