import {useCallback, useEffect, useState} from "react";
import _axios from "../axiosInstance.js";
import {getUserFullName, isAuthenticated} from "../auth.js";
import {Button, Form, ListGroup} from "react-bootstrap";

function CommentsSection ({eventId}){

    const [comments, setComments] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);

    const [newComment, setNewComment] = useState({
        author: "",
        text: ""
    });

    const fetchComments = useCallback(() => {
        _axios.get(`/comments/${eventId}?page=${page}&size=5`)
            .then(res => {
                if (page === 1) {
                    setComments(res.data.comments);
                } else {
                    setComments(prev => [...prev, ...res.data.comments]);
                }
                setTotalPages(res.data.totalPages);
            })
            .catch(err => console.error("Error fetching comments:", err));
    }, [eventId, page]);

    // useEffect(() => {
    //     fetchComments();
    // }, [page]);
    useEffect(() => {
        fetchComments();
    }, [fetchComments]);

    useEffect(() => {
        if (isAuthenticated()) {
            setNewComment(prev => ({ ...prev, author: getUserFullName() }));
            //setNewComment(author: getUserFullName());
        }
    }, []);

    const handleSubmit = (e) => {
        e.preventDefault();
        _axios.post(`/comments`, {
            author : newComment.author,
            text : newComment.text,
            event_id : eventId
        })
            .then(() => {
                setNewComment({ author: isAuthenticated() ? getUserFullName() : "", text: "" });
                fetchComments(); // osveži listu
            })
            .catch(err => console.error("Error adding comment:", err));
    };

    return (
        <div className="mt-4 text-start">
            <h3>Comments</h3>

            {comments.length === 0 ? (
                <p>No comments yet.</p>
            ) : (
                <>
                    <ListGroup variant="flush">
                        {comments.map(c => (
                            <ListGroup.Item key={c.id}>
                                <div className="d-flex justify-content-between">
                                    <strong>{c.author}</strong>
                                    <small className="text-muted">
                                        {new Date(c.created_at).toLocaleString()}
                                    </small>
                                </div>
                                <p className="mb-1">{c.text}</p>
                                {/*<div>*/}
                                {/*     {c.likes} &nbsp;&nbsp;  {c.dislikes}*/}
                                {/*</div>*/}
                            </ListGroup.Item>
                        ))}
                    </ListGroup>

                    {page < totalPages && (
                        <div className="text-center mt-3">
                            <Button onClick={() => setPage(page + 1)}>Load more</Button>
                        </div>
                    )}
                </>
            )}

            {/* Forma za dodavanje komentara */}
            <h4 className="mt-4">Add a comment</h4>
            <Form onSubmit={handleSubmit}>
                <Form.Group className="mb-2">
                    <Form.Label>Author</Form.Label>
                    <Form.Control
                        type="text"
                        value={newComment.author}
                        disabled={isAuthenticated()}
                        onChange={(e) => setNewComment({ ...newComment, author: e.target.value })}
                        required
                    />
                </Form.Group>

                <Form.Group className="mb-2">
                    <Form.Label>Comment</Form.Label>
                    <Form.Control
                        as="textarea"
                        rows={3}
                        value={newComment.text}
                        onChange={(e) => setNewComment({ ...newComment, text: e.target.value })}
                        required
                    />
                </Form.Group>

                <Button type="submit">Post Comment</Button>
            </Form>
        </div>
    );

}

export default CommentsSection;