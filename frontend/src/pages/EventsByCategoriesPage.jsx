import {useEffect, useState} from "react";
import { Table, Row, Col, Pagination } from "react-bootstrap";
import _axios from "../axiosInstance.js";
import {Link} from "react-router-dom";

function EventsByCategoryPage() {
    const [categories, setCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState(null);
    const [pageCategory, setPageCategory] = useState(1);
    const [totalPagesCategory, setTotalPagesCategory] = useState(1);

    const [events, setEvents] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    useEffect(() => {
        _axios.get(`/categories?page=${pageCategory}&size=10`)
            .then(res => {
                setCategories(res.data.categories);
                setTotalPagesCategory(res.data.totalPages);
            })
            .catch(err => console.error("Error fetching categories:", err));
    },[pageCategory]);


    useEffect(() => {
        if (selectedCategory) {
            _axios.get(`/events/category/${selectedCategory.category_name}?page=${page}&size=10`)
                .then(res => {
                    setEvents(res.data.events);
                    setTotalPages(res.data.totalPages);
                })
                .catch(err => console.error("Error fetching events:", err));
        }
    }, [selectedCategory, page]);

    return (
        <Row>
            {/* Leva strana - kategorije */}
            <Col md={4}>
                <h3>Categories</h3>
                <Table striped bordered hover>
                    <thead>
                    <tr>
                        <th>Category</th>
                    </tr>
                    </thead>
                    <tbody>
                    {categories.map(cat => (
                        <tr
                            key={cat.category_name}
                            onClick={() => {
                                setSelectedCategory(cat);
                                setPage(1);
                            }}
                            style={{
                                cursor: "pointer",
                                backgroundColor: selectedCategory === cat.category_name ? "#f0f0f0" : "white"
                            }}
                        >
                            <td>{cat.category_name}</td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
                <Pagination>
                    {[...Array(totalPagesCategory).keys()].map(num => (
                        <Pagination.Item
                            key={num + 1}
                            active={num + 1 === pageCategory}
                            onClick={() => setPageCategory(num + 1)}
                        >
                            {num + 1}
                        </Pagination.Item>
                    ))}
                </Pagination>
            </Col>

            {/* Desna strana - eventovi za izabranu kategoriju */}
            <Col md={8}>
                <h3>
                    {selectedCategory ? `Events in ${selectedCategory.category_name}` : "Select a category"}
                </h3>

                {selectedCategory && (
                    <>
                        <Table striped bordered hover>
                            <thead>
                            <tr>
                                <th>Title</th>
                                <th>Description</th>
                                <th>Published</th>
                            </tr>
                            </thead>
                            <tbody>
                            {events.map(e => (
                                <tr key={e.id}>
                                    <td>
                                        <Link to={`/events/${e.id}`}>{e.title}</Link>
                                    </td>
                                    <td>{e.description.length > 30 ? e.description.slice(0, 30) + "..." : e.description}</td>
                                    <td>{new Date(e.created_at).toLocaleDateString()}</td>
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
                    </>
                )}
            </Col>
        </Row>
    );

}
export default EventsByCategoryPage;