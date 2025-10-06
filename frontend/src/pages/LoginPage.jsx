import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Form, Button, Card } from "react-bootstrap";
import _axios from "../axiosInstance.js";

function LoginPage() {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [errorMessage, setErrorMessage] = useState('');
    const navigate = useNavigate();

    const handleSubmit = (e) => {
        e.preventDefault();

        _axios.post("/users/login", { email, password })
            .then(res => {
                if (res.data.jwt) {
                    localStorage.setItem('jwt', res.data.jwt);
                    navigate("/");
                } else {
                    alert(res.data.message || "Login failed");
                }
            })
            .catch(err => {
                setErrorMessage('Invalid email or password!');
                console.error('Login failed', err);
                alert("Login failed");
            });
    };

    return (
        <Card className="p-4">
            <h3>Login</h3>
            {errorMessage && <div className="alert alert-danger">{errorMessage}</div>}
            <Form onSubmit={handleSubmit}>
                <Form.Group className="mb-3">
                    <Form.Label>Email</Form.Label>
                    <Form.Control
                        type="email"
                        value={email}
                        onChange={e => setEmail(e.target.value)}
                    />
                </Form.Group>
                <Form.Group className="mb-3">
                    <Form.Label>Password</Form.Label>
                    <Form.Control
                        type="password"
                        value={password}
                        onChange={e => setPassword(e.target.value)}
                    />
                </Form.Group>
                <Button type="submit">Login</Button>
            </Form>
        </Card>
    );
}

export default LoginPage;
