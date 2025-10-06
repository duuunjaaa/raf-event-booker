import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Pagination, Table } from "react-bootstrap";
import _axios from "../axiosInstance.js";

function HomePage() {
    const [events, setEvents] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    useEffect(() => {
        _axios.get(`/events?page=${page}&size=10`)
            .then(res => {
                setEvents(res.data.events);
                setTotalPages(res.data.totalPages);
            })
            .catch(err => {
                console.error("Error fetching events:", err);
            });
    }, [page]);

    return (
        <div>
            <h2>Newest Events</h2>
            <Table striped bordered hover>
                <tr>
                    <th>Title</th>
                    <th>Description</th>
                    <th>Published</th>
                    <th>Category</th>
                </tr>
                <tbody>
                {events.map(ev => (
                    <tr key={ev.id}>
                        <td>
                            <Link to={`/events/${ev.id}`}>{ev.title}</Link>
                        </td>
                        <td>{ev.description.length > 30 ? ev.description.slice(0, 30) + "..." : ev.description}</td>
                        <td>{new Date(ev.created_at).toLocaleDateString()}</td>
                        <td>{ev.category_name}</td>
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

export default HomePage;