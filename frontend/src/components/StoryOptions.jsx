// src/components/StoryOptions.jsx
import React from 'react';

function StoryOptions({ onSelect }) {
  return (
    <div className="mt-3">
      <h5>Check user stories in Individual or Multiple</h5>
      <div className="btn-group mt-2">
        <button
          className="btn btn-outline-primary"
          onClick={() => onSelect('Individual')}
        >
          Individual
        </button>
        <button
          className="btn btn-outline-secondary"
          onClick={() => onSelect('Multiple')}
        >
          Multiple
        </button>
      </div>
    </div>
  );
}

export default StoryOptions;
