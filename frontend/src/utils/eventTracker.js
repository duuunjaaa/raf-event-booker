export function hasViewedEvent(eventId) {
    const viewed = JSON.parse(localStorage.getItem("viewedEvents") || "[]");
    return viewed.includes(eventId);
}

export function markViewed(eventId) {
    const viewed = JSON.parse(localStorage.getItem("viewedEvents") || "[]");
    if (!viewed.includes(eventId)) {
        viewed.push(eventId);
        localStorage.setItem("viewedEvents", JSON.stringify(viewed));
    }
}

export function hasLikedEvent(eventId) {
    const liked = JSON.parse(localStorage.getItem("likedEvents") || "[]");
    return liked.includes(eventId);
}

export function markLiked(eventId) {
    const liked = JSON.parse(localStorage.getItem("likedEvents") || "[]");
    if (!liked.includes(eventId)) {
        liked.push(eventId);
        localStorage.setItem("likedEvents", JSON.stringify(liked));
    }
}

export function hasDislikedEvent(eventId) {
    const disliked = JSON.parse(localStorage.getItem("dislikedEvents") || "[]");
    return disliked.includes(eventId);
}

export function markDisliked(eventId) {
    const disliked = JSON.parse(localStorage.getItem("dislikedEvents") || "[]");
    if (!disliked.includes(eventId)) {
        disliked.push(eventId);
        localStorage.setItem("dislikedEvents", JSON.stringify(disliked));
    }
}

export function clearAllTrackedEvents() {
    localStorage.removeItem("viewedEvents");
    localStorage.removeItem("likedEvents");
    localStorage.removeItem("dislikedEvents");
}
