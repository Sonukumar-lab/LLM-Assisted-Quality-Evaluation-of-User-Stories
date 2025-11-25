// src/components/StoryInput.jsx
import React from 'react';

function StoryInput({ userStory, setUserStory }) {
  return (
    <textarea
      className="story-input-box"
      rows="4"
      value={userStory}
      placeholder="Write your user story here..."
      onChange={(e) => setUserStory(e.target.value)}
    ></textarea>
  );
}

export default StoryInput;
