import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {Card, Button, Spinner} from "react-bootstrap";
import _axios from "../axiosInstance.js";
import CommentsSection from "../components/CommentsSection.jsx";
import TagDisplay from "../components/TagDisplay.jsx";
import "./EventPage.css"
import {hasViewedEvent, markViewed} from "../utils/eventTracker.js";
import {getPayload, isAuthenticated} from "../auth.js";

function EventDetailPage() {
    const { id } = useParams();
    const [event, setEvent] = useState(null);
    const[eventTags, setEventTags] = useState([]);
    const [loading, setLoading] = useState(true);

    const[rsvpDone, setRsvpDone] = useState(false);

    useEffect(() => {
        if(isAuthenticated()) {
            _axios.get(`/rsvp?event_id=${id}&user_id=${getPayload().user_id}`)
                .then(res => {
                    setRsvpDone(res.data.exists);
                })
                .catch(err => {
                    console.error("Error finding RSVP:", err);
                });
        }
    }, []);

    useEffect(() => {
        if(!id) return;

        if (!hasViewedEvent(id)) {
            markViewed(id);
            _axios.put(`/events/${id}/view`)
                .catch(err => {
                    console.log("Error when recording view: ", err);
                })
        }
    }, [id]);

    useEffect(() =>{
        _axios.get(`/events/${id}/tags`)
            .then(res=>{
                setEventTags(res.data);
            })
            .catch(err =>{
                console.error("Error fetching tags:", err);
            })
    })


    useEffect(() => {
        console.log("EventDetailPage mounted with id =", id)

        _axios.get(`/events/${id}`)
            .then(res => {
                console.log("API response:", res);
                setEvent(res.data);
                setLoading(false);
            })
            .catch(err => {
                console.error("Error fetching event:", err);
                setLoading(false);
            });
    }, [id, rsvpDone]);

    if (loading) return <Spinner animation="border" />;

    if (!event) return <p>Event not found.</p>;


    function handleRsvp()
    {
        if(isAuthenticated()){

            _axios.post("/rsvp", {
                event_id:id,
                user_id:getPayload().user_id
            }).then(response => {
                if (response.data.message === "Rsvp added") {
                    setRsvpDone(true);
                }
            })
                .catch(error => {
                    console.error("RSVP failed:", error);
                });
        }
    }

    return (
        <div className="event-page">
            <div className="event-left">
            <Card className="pt-4 text-start">
                <h2>{event.title}</h2>
                <p><strong>Description:</strong> {event.description}</p>
                <p><strong>Date of the Event:</strong> {new Date(event.event_time).toLocaleString()}</p>
                <p><strong>Location:</strong> {event.location}</p>
                <p><strong>Category:</strong> {event.category_name}</p>
                <p><strong>Author:</strong> {event.first_name}{" "}{event.last_name}</p>
                <p><strong>Created At:</strong> {new Date(event.created_at).toLocaleDateString()}</p>
                <p><strong>Views:</strong> {event.views}</p>
                <p>
                    <strong>Capacity:</strong> {event.capacity == null || event.capacity <= 0 ? "Not specified" : event.capacity}
                </p>
                <p><strong>Likes:</strong> {event.likes}</p>
                <p><strong>Dislikes:</strong> {event.dislikes}</p>

                <div className="mt-3">
                    {event.capacity != null && event.capacity > 0 && (
                        <Button
                            variant={rsvpDone ? "secondary" : "success"}
                            className="me-2"
                            onClick={handleRsvp}
                        disabled={rsvpDone}
                        >{rsvpDone ? "already RSVPed" : "RSVP"}
                        </Button>
                    )}
                    <Button variant="primary" className="me-2">Like</Button>
                    <Button variant="danger" className="me-2">Dislike</Button>
                </div>
            </Card>
            <TagDisplay tags={eventTags}/>
            </div>
            <div className="event-right">
            <CommentsSection eventId={id} />
            </div>
        </div>
    );
}

export default EventDetailPage;
