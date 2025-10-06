import { useEffect, useState } from "react";
import {Link, useParams} from "react-router-dom";
import { Table, Pagination } from "react-bootstrap";
import _axios from "../axiosInstance.js";

function EventsWithTagPage() {
    const { tagName } = useParams();

    const [events, setEvents] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    useEffect(() => {
        _axios.get(`/events/tags/${tagName}?page=${page}&size=10`)
            .then(res => {
                console.log("After calling get /events/tags/" + tagName);
                setEvents(res.data.events);
                setTotalPages(res.data.totalPages);
            })
            .catch(err => {
                console.error("Error fetching events:", err);
            });
    }, [tagName, page]);

    return(
        <div>
            <h2>Events with the tag: "{tagName}"</h2>

            {events.length === 0 ? (
                <p>No results found.</p>
            ) : (
                <>
                    <Table striped bordered hover>
                        <thead>
                        <tr>
                            <th>Title</th>
                            <th>Description</th>
                            <th>Published</th>
                            <th>Category</th>
                        </tr>
                        </thead>
                        <tbody>
                        {events.map(ev => (
                            <tr key={ev.id}>
                                <td><Link to={`/events/${ev.id}`}>{ev.title}</Link></td>
                                <td>{ev.description.substring(0, 50)}...</td>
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
                </>
            )}
        </div>
    );
}
export default EventsWithTagPage;