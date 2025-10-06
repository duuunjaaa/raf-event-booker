import { useEffect, useState } from "react";
import { Table, Button, Pagination, Form, Card, Row, Col } from "react-bootstrap";
import _axios from "../axiosInstance.js";

function UsersPage() {
    const [users, setUsers] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    const [showForm, setShowForm] = useState(false);
    const [editingUser, setEditingUser] = useState(null); // null => create, user => edit

    const [formData, setFormData] = useState({
        first_name: "",
        last_name: "",
        email: "",
        role: "EVENT_CREATOR",
        password: "",
        confirmPassword: ""
    });

    useEffect(() => {
        fetchUsers();
    }, [page]);

    const fetchUsers = () => {
        _axios.get(`/users?page=${page}&size=10`)
            .then(res => {
                setUsers(res.data.users);
                setTotalPages(res.data.totalPages);
            })
            .catch(err => console.error("Error fetching users:", err));
    };

    const handleActivateToggle = (userId, active) => {
        _axios.put(`/users/${userId}/status`, { active: !active })
            .then(() => fetchUsers())
            .catch(err => console.error("Error toggling user:", err));
    };

    const handleFormSubmit = (e) => {
        e.preventDefault();
        if (!editingUser && formData.password !== formData.confirmPassword) {
            alert("Passwords do not match!");
            return;
        }

        if (editingUser) {
            // Update user
            _axios.put(`/users/${editingUser.id}`, {
                "email": formData.email,
                "first_name": formData.first_name,
                "last_name": formData.last_name,
                "role": formData.role,
                "is_active":"true",
                "hashed_password":formData.password
            })
                .then(() => {
                    fetchUsers();
                    setShowForm(false);
                    setEditingUser(null);
                    resetForm();
                })
                .catch(err => console.error("Error updating user:", err));
        } else {
            // Create new user
            _axios.post("/users", {
                "email": formData.email,
                "first_name": formData.first_name,
                "last_name": formData.last_name,
                "role": formData.role,
                "is_active": "true",
                "hashed_password":formData.password
            })
                .then(() => {
                    fetchUsers();
                    setShowForm(false);
                    resetForm();
                })
                .catch(err => console.error("Error creating user:", err));
        }
    };

    const resetForm = () => {
        setFormData({
            first_name: "",
            last_name: "",
            email: "",
            role: "EVENT_CREATOR",
            password: "",
            confirmPassword: ""
        });
    };

    const handleEdit = (user) => {
        setEditingUser(user);
        setFormData({
            first_name: user.first_name,
            last_name: user.last_name,
            email: user.email,
            role: user.role,
            password: "",
            confirmPassword: ""
        });
        setShowForm(true);
    };

    return (
        <div>
            <h2>Users</h2>
            <Button className="mb-3" onClick={() => {
                resetForm();
                setEditingUser(null);
                setShowForm(!showForm);
            }}>
                {showForm ? "Close Form" : "Create New"}
            </Button>

            {showForm && (
                <Card className="mb-3 p-3">
                    <h4>{editingUser ? "Edit User" : "Create New User"}</h4>
                    <Form onSubmit={handleFormSubmit}>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>First Name</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={formData.first_name}
                                        onChange={(e) => setFormData({ ...formData, first_name: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Last Name</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={formData.last_name}
                                        onChange={(e) => setFormData({ ...formData, last_name: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                        </Row>

                        <Form.Group className="mb-2">
                            <Form.Label>Email</Form.Label>
                            <Form.Control
                                type="email"
                                value={formData.email}
                                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                                required
                            />
                        </Form.Group>

                        <Form.Group className="mb-2">
                            <Form.Label>Role</Form.Label>
                            <Form.Select
                                value={formData.role}
                                onChange={(e) => setFormData({ ...formData, role: e.target.value })}
                            >
                                <option value="EVENT_CREATOR">Event Creator</option>
                                <option value="ADMIN">Admin</option>
                            </Form.Select>
                        </Form.Group>

                        {!editingUser && (
                            <>
                                <Form.Group className="mb-2">
                                    <Form.Label>Password</Form.Label>
                                    <Form.Control
                                        type="password"
                                        value={formData.password}
                                        onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                                <Form.Group className="mb-2">
                                    <Form.Label>Confirm Password</Form.Label>
                                    <Form.Control
                                        type="password"
                                        value={formData.confirmPassword}
                                        onChange={(e) => setFormData({ ...formData, confirmPassword: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                            </>
                        )}

                        <Button type="submit">{editingUser ? "Save Changes" : "Create User"}</Button>
                    </Form>
                </Card>
            )}

            <Table striped bordered hover>
                <thead>
                <tr>
                    <th>First Name</th>
                    <th>Last Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Active</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {users.map(u => (
                    <tr key={u.id}>
                        <td>{u.first_name}</td>
                        <td>{u.last_name}</td>
                        <td>{u.email}</td>
                        <td>{u.role}</td>
                        <td>{u.active ? "Yes" : "No"}</td>
                        <td>
                            <Button variant="warning" size="sm" onClick={() => handleEdit(u)}>Edit</Button>{" "}
                            {u.role.toUpperCase() !== "ADMIN" && (
                                <Button
                                    variant={u.active ? "danger" : "success"}
                                    size="sm"
                                    onClick={() => handleActivateToggle(u.id, u.active)}
                                >
                                    {u.active ? "Deactivate" : "Activate"}
                                </Button>
                            )}
                        </td>
                    </tr>
                ))}
                </tbody>
            </Table>

            <Pagination>
                {[...Array(totalPages).keys()].map(num => (
                    <Pagination.Item
                        key={num + 1}
                        active={num + 1 === page}
                        onClick={() => setPage(num + 1)}
                    >
                        {num + 1}
                    </Pagination.Item>
                ))}
            </Pagination>
        </div>
    );
}

export default UsersPage;
