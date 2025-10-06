import { useEffect, useState } from "react";
import { useSearchParams, Link } from "react-router-dom";
import { Table, Pagination } from "react-bootstrap";
import _axios from "../axiosInstance.js";

function SearchResultPage() {
    const [searchParams] = useSearchParams();
    const query = searchParams.get("query") || "";

    const [results, setResults] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    useEffect(() => {
        if (query) {
            _axios.get(`/events/search?query=${encodeURIComponent(query)}&page=${page}&size=10`)
                .then(res => {
                    setResults(res.data.events);
                    setTotalPages(res.data.totalPages);
                })
                .catch(err => console.error("Error searching events:", err));
        }
    }, [query, page]);

    return (
        <div>
            <h2>Search results for "{query}"</h2>

            {results.length === 0 ? (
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
                        {results.map(ev => (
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
export default SearchResultPage;