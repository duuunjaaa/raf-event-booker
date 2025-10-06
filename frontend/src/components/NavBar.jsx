import {Navbar, Nav, Container, Button, Form} from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";
import {getPayload, isAdmin, isAuthenticated, logout} from "../auth.js";
import {useState} from "react";

function NavBar (){
    const navigate = useNavigate();  // Funkcija za navigaciju između stranica
    const payload = getPayload();

    const handleLogout = () => {
        logout(navigate);
    };

    const [query, setQuery] = useState("");

    const handleSearch = (e) => {
        e.preventDefault();
        if (query.trim() !== "") {
            navigate(`/search?query=${encodeURIComponent(query)}`);
            setQuery("");
        }
    };

    return  (
        <Navbar bg="light" expand="lg">
            <Container>
                <Navbar.Brand as={Link} to="/">RAF Event Booker</Navbar.Brand>
                <Navbar.Toggle aria-controls="navbar" />
                <Navbar.Collapse id="navbar">
                    <Nav className="me-auto">
                        <Nav.Link as={Link} to="/">Home</Nav.Link>
                        <Nav.Link as={Link} to="/popular">Popular</Nav.Link>
                        <Nav.Link as={Link} to="/events/categories">Events By Categories</Nav.Link>
                        {isAuthenticated() && <Nav.Link as={Link} to="/categories">Categories</Nav.Link>}
                        {isAuthenticated() && <Nav.Link as={Link} to="/events">Events</Nav.Link>}
                        {isAdmin() && <Nav.Link as={Link} to="/users">Users</Nav.Link>}
                    </Nav>
                    {/* Search bar */}
                    <Form className="d-flex" onSubmit={handleSearch}>
                        <Form.Control
                            type="search"
                            placeholder="Search events..."
                            className="me-2"
                            value={query}
                            onChange={(e) => setQuery(e.target.value)}
                        />
                        <Button type="submit" variant="outline-primary">Search</Button>
                    </Form>
                    <Nav>
                        {isAuthenticated() ? (
                            <>
                                <span className="me-2">Hello, {payload?.first_name}</span>
                                <Button variant="outline-danger" onClick={handleLogout}>Logout</Button>
                            </>
                        ) : (
                            <Button as={Link} to="/login" variant="outline-primary">Login</Button>
                        )}
                    </Nav>
                </Navbar.Collapse>
            </Container>
        </Navbar>
    );
}

export default NavBar;
