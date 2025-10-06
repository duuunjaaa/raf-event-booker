import React from 'react';
import './TagDisplay.css';

function TagDisplay({ tags }) {
    return (
        <div className="tag-list">
            {tags.map((tag) => (
                <a key={tag} href={`/events/tags/${tag}`} className="tag-item">
                    {tag}
                </a>
            ))}
        </div>
    );
}

export default TagDisplay;