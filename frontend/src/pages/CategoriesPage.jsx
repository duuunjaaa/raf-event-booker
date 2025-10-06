import { useEffect, useState } from "react";
import { Table, Button, Pagination, Form, Card, Row, Col } from "react-bootstrap";
import _axios from "../axiosInstance.js";

function CategoriesPage() {
    const [categories, setCategories] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    const [errorMessage, setErrorMessage] = useState("");

    const [showForm, setShowForm] = useState(false);
    const [editingCategory, setEditingCategory] = useState(null); // null => create, category => edit

    const [formData, setFormData] = useState({
        category_name: "",
        description:""
    });

    const resetForm = () => {
        setFormData({
            category_name: "",
            description: ""
        });
    };

    useEffect(() => {
        fetchCategories();
    }, [page]);

    const fetchCategories = () => {
        _axios.get(`/categories?page=${page}&size=10`)
            .then(res => {
                setCategories(res.data.categories);
                setTotalPages(res.data.totalPages);
            })
            .catch(err => console.error("Error fetching categories:", err));
    };

    const handleEdit = (category) => {
        setEditingCategory(category);
        setFormData({
            category_name: category.category_name,
            description: category.description
        });
        setShowForm(true);
    };

    const handleFormSubmit = (e) => {
        e.preventDefault();
        if (editingCategory) {
            // Update user
            // (category_name mi je pk u tabeli categories, pa ne moze da se edituje ime kategorije..)
            _axios.put(`/categories/${editingCategory.category_name}`, {
                "category_name": editingCategory.category_name,
                "description": formData.description
            })
                .then(() => {
                    fetchCategories();
                    setShowForm(false);
                    setEditingCategory(null);
                    resetForm();
                })
                .catch(err => console.error("Error updating category:", err));
        } else {
            _axios.post("/categories", {
                "category_name": formData.category_name,
                "description": formData.description
            })
                .then(() => {
                    fetchCategories();
                    setShowForm(false);
                    resetForm();
                })
                .catch(err => console.error("Error creating category:", err));
        }
    };

    const handleDelete = (category) => {
        _axios.delete(`/categories/${category.category_name}`)
            .then(() => {
                fetchCategories();
                setErrorMessage("");
            })
            .catch(err => {
                if (err.response) {
                    const msg = err.response.data?.error || "Could not delete category.";
                    setErrorMessage(msg);
                } else {
                    console.error("Network error:", err);
                    setErrorMessage("Network error while deleting category.");
                }
            });
    }

    return (
        <div>
            <h2>Categories</h2>
            <Button className="mb-3" onClick={() => {
                resetForm();
                setEditingCategory(null);
                setShowForm(!showForm);
            }}>
                {showForm ? "Close Form" : "Create New"}
            </Button>

            {showForm && (
                <Card className="mb-3 p-3">
                    <h4>{editingCategory ? "Edit Category" : "Create New Category"}</h4>
                    <Form onSubmit={handleFormSubmit}>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Category Name</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={formData.category_name}
                                        onChange={(e) => setFormData({ ...formData, category_name: e.target.value })}
                                        required
                                        disabled={!!editingCategory}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Description</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={formData.description}
                                        onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                        <Button type="submit">{editingCategory ? "Save Changes" : "Create Category"}</Button>
                    </Form>
                </Card>
            )}
            {errorMessage && (
                <div className="alert alert-danger alert-dismissible fade show" role="alert">
                    {errorMessage}
                    <button type="button" className="btn-close" onClick={() => setErrorMessage("")}></button>
                </div>
            )}
            <Table striped bordered hover>
                <thead>
                <tr>
                    <th>Category Name</th>
                    <th>Description</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {categories.map(c => (
                    <tr key={c.category_name}>
                        <td>{c.category_name}</td>
                        <td>{c.description}</td>
                        <td>
                            <Button variant="warning" size="sm" onClick={() => handleEdit(c)}>Edit</Button>{" "}
                            <Button variant="danger" size="sm" onClick={() => handleDelete(c)}>Delete</Button>{" "}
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
export default CategoriesPage;