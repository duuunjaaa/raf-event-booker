import {useEffect, useState} from "react";
import _axios from "../axiosInstance.js";
import {Table} from "react-bootstrap";
import {Link} from "react-router-dom";

function PopularPage() {
    const [events, setEvents] = useState([]);

    useEffect(() => {
        _axios.get(`/events/most-viewed`)
            .then(res => {
                setEvents(res.data);
            })
            .catch(err => {
                console.error("Error fetching events:", err);
            });
    }, []);

    return (
        <div>
            <h2>Most viewed events</h2>
            <Table striped bordered hover>
                <tr>
                    <th>Title</th>
                    <th>Description</th>
                </tr>
                <tbody>
                {events.map(ev => (
                    <tr key={ev.id}>
                        <td>
                            <Link to={`/events/${ev.id}`}>{ev.title}</Link>
                        </td>
                        <td>{ev.description.length > 30 ? ev.description.slice(0, 30) + "..." : ev.description}</td>
                    </tr>
                ))}
                </tbody>
            </Table>
        </div>
    );
}
export default PopularPage;