// Funkcije za autentikaciju korisnika -> proverava JWT
export const isAuthenticated = () => {
    const jwt = localStorage.getItem("jwt");
    if (!jwt) return false;

    try {
        const parts = jwt.split(".");
        if (parts.length !== 3) return false; // JWT mora imati tri dela

        const payload = JSON.parse(atob(parts[1])); // Dekodiramo payload

        if (!payload.exp) return false; // Ako nema exp, nije validan

        return Date.now() < payload.exp * 1000; // Proverava da li je token istekao
    } catch (error) {
        console.error("Greška pri dekodiranju JWT tokena:", error);
        return false; // Ako dođe do greške, vraća false
    }
};

// Vraća payload iz JWT
export const getPayload = () => {
    const jwt = localStorage.getItem("jwt");
    if (!jwt) return null;

    try {
        return decodePayload(jwt);
    } catch (error) {
        console.error("Greska pri dekodiranju payload-a:", error)
        return null;
    }
};

export const getUserFullName = () => {
    const jwt = localStorage.getItem("jwt");
    if (!jwt) return "";
    try {
        const payload = getPayload();
        return payload.first_name + " " + payload.last_name;
    } catch {
        return "";
    }
};

// Provera da li je user admin
export const isAdmin = () => {
    const payload = getPayload();
    return payload?.role.toUpperCase() === "ADMIN" && isAuthenticated();
};

// Provera da li je user event creator
// export const isEventCreator = () => {
//     const payload = getPayload();
//     return payload?.role.toUpperCase() === "EVENT_CREATOR" && isAuthenticated();
// };

// Helper funkcija
function decodePayload(jwt) {
    const parts = jwt.split(".");
    if (parts.length !== 3) throw new Error("Nevalidan JWT format");

    return JSON.parse(atob(parts[1]));
}


// Funkcija za odjavu korisnika
export const logout = (navigate) => {
    localStorage.removeItem("jwt");

    navigate("/login");
};