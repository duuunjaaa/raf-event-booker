import {useEffect, useState} from "react";
import { Table, Button, Pagination, Form, Card, Row, Col } from "react-bootstrap";
import _axios from "../axiosInstance.js";
import {getPayload} from "../auth.js";
import {Link} from "react-router-dom";

function EventsPage() {
    const [events, setEvents] = useState([]);
    const [categories, setCategories] = useState([]);
    const [tags, setTags] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    const [errorMessage, setErrorMessage] = useState("");

    const [showForm, setShowForm] = useState(false);
    const [editingEvent, setEditingEvent] = useState(null); // null => create, event => edit

    const payload = getPayload()


    const [formData, setFormData] = useState({
        title: "",
        description: "",
        location: "",
        capacity: "",
        event_time: "",
        category_name:"",
        tags:""
    });

    const resetForm = () => {
        setFormData({
            title: "",
            description: "",
            location: "",
            capacity: "",
            event_time: "",
            category_name:"",
            tags:""
        });
    };

    useEffect(() => {
        fetchEvents();
    }, [page]);

    const fetchEvents = () => {
        _axios.get(`/events?page=${page}&size=10`)
            .then(res => {
                setEvents(res.data.events);
                setTotalPages(res.data.totalPages);
            })
            .catch(err => console.error("Error fetching users:", err));
    };


    useEffect(() => {
        _axios.get(`/categories/all`)
            .then(res => {
                setCategories(res.data.categories);
            })
            .catch(err => console.error("Error fetching categories:", err));
    }, []);

    useEffect(() => {
        if (editingEvent) {
            _axios.get(`/events/${editingEvent.id}/tags`)
                .then(res => setFormData(prev => ({ ...prev, tags: res.data.join(", ") })));
        }
    }, [editingEvent]);

    const handleFormSubmit = (e) =>{
        e.preventDefault();
        if(editingEvent){
            // Edit event
            _axios.put(`/events/${editingEvent.id}`, {
                title:formData.title,
                description:formData.description,
                event_time:formData.event_time,
                location:formData.location,
                creator_id: editingEvent.creator_id,
                category_name:formData.category_name,
                capacity:formData.capacity === "" ? null : Number(formData.capacity),
                tags:formData.tags.split(",").map(t => t.trim()).filter(t => t.length > 0)

            }).then(() => {
                fetchEvents();
                setShowForm(false);
                setEditingEvent(null);
                resetForm();
            }).catch(err => console.error("Error updating event:", err));
        }
        else{
            // Create Event
            _axios.post("/events", {
                title:formData.title,
                description:formData.description,
                event_time:formData.event_time,
                location:formData.location,
                creator_id: payload.user_id,
                category_name:formData.category_name,
                capacity:formData.capacity === "" ? null : Number(formData.capacity),
                tags:formData.tags.split(",").map(t => t.trim()).filter(t => t.length > 0)
            }).then(() => {
                fetchEvents();
                setShowForm(false);
                setEditingEvent(null);
                resetForm();
            }).catch(err => console.error("Error creating event:", err));
        }
    }

    const handleEdit = (e) => {
        setEditingEvent(e);
        setFormData({
            title: e.title,
            description: e.description,
            location: e.location,
            capacity: e.capacity,
            event_time: e.event_time,
            category_name: e.category_name,
            tags:tags
        })
        setShowForm(true);
    }

    const handleDelete = (e) => {
        _axios.delete(`/events/${e.id}`)
            .then(() => {
                fetchEvents();
                setErrorMessage("");
            })
            .catch(err => {
                if (err.response) {
                    const msg = err.response.data?.error || "Could not delete event.";
                    setErrorMessage(msg);
                } else {
                    console.error("Network error:", err);
                    setErrorMessage("Network error while deleting event.");
                }
            });
    }

    return (
        <div>
            <h2>Events</h2>
            <Button className="mb-3" onClick={() => {
                resetForm();
                setEditingEvent(null);
                setShowForm(!showForm);
            }}>
                {showForm ? "Close Form" : "Create New"}
            </Button>

            {showForm && (
                <Card className="mb-3 p-3">
                    <h4>{editingEvent ? "Edit Event" : "Create New Event"}</h4>
                    <Form onSubmit={handleFormSubmit}>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Title</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={formData.title}
                                        onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                        required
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
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Date and time of the event</Form.Label>
                                    <Form.Control
                                        type="datetime-local"
                                        value={formData.event_time}
                                        onChange={(e) => setFormData({ ...formData, event_time: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Location</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={formData.location}
                                        onChange={(e) => setFormData({ ...formData, location: e.target.value })}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Category</Form.Label>
                                    <Form.Select
                                        value={formData.category_name}
                                        onChange={(e) => setFormData({ ...formData, category_name: e.target.value })}
                                        required>
                                        <option value="">-- Select category --</option>
                                        {categories.map(cat => (
                                            <option key={cat.category_name} value={cat.category_name}>
                                                {cat.category_name}
                                            </option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>
                            </Col>
                            <Col>
                                <Form.Group className="mb-2">
                                    <Form.Label>Tags</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Enter tags separated by commas"
                                        value={formData.tags || ""}
                                        onChange={(e) => setFormData({ ...formData, tags: e.target.value })}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-2">
                                    <Form.Label>Capacity</Form.Label>
                                    <Form.Control
                                        type="number"
                                        value={formData.capacity ?? ""}
                                        onChange={(e) => setFormData({ ...formData, capacity: e.target.value })}
                                        // required
                                    />
                                </Form.Group>
                            </Col>
                        </Row>

                        <Button type="submit">{editingEvent ? "Save Changes" : "Create Event"}</Button>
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
                    <th>Title</th>
                    <th>Author</th>
                    <th>Published</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {events.map(e => (
                    <tr key={e.id}>
                        <td>
                            <Link to={`/events/${e.id}`}>{e.title}</Link>
                        </td>
                        <td>{e.first_name + " " + e.last_name}</td>
                        <td>{e.created_at}</td>
                        <td>
                            <Button variant="warning" size="sm" onClick={() => handleEdit(e)}>Edit</Button>{" "}
                            <Button variant="danger" size="sm" onClick={() => handleDelete(e)}>Delete</Button>{" "}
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
export default EventsPage;