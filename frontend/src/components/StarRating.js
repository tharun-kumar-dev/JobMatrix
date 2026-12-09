import React from 'react';
import PropTypes from 'prop-types';
import { Star } from 'lucide-react';

/**
 * StarRating component for displaying and selecting ratings.
 *
 * Features:
 * - Displays a row of stars
 * - Supports read-only mode (display only)
 * - Supports interactive mode (click to select)
 * - Shows the current rating value
 * - Customizable size, color, and number of stars
 *
 * @param {Object} props - Component props
 * @param {number} props.value - Current rating value (1-5)
 * @param {number} props.maxStars - Maximum number of stars (default: 5)
 * @param {Function} props.onRatingChange - Callback when rating changes
 * @param {boolean} props.readOnly - Whether the rating is read-only
 * @param {string} props.size - Size of stars ('xs', 'sm', 'md', 'lg', 'xl')
 * @param {string} props.kind - Color scheme ('default', 'yellow', 'blue', 'red', 'green')
 * @param {boolean} props.showLabel - Whether to show rating label
 * @param {string} props.className - Additional CSS class
 */
function StarRating({
  value = 0,
  maxStars = 5,
  onRatingChange,
  readOnly = false,
  size = 'md',
  kind = 'yellow',
  showLabel = true,
  className = '',
  'aria-label': ariaLabel = 'Rating'
}) {
  const sizeClasses = {
    xs: 'w-3 h-3',
    sm: 'w-4 h-4',
    md: 'w-5 h-5',
    lg: 'w-6 h-6',
    xl: 'w-8 h-8'
  };

  const colorClasses = {
    default: {
      filled: 'text-gray-300',
      empty: 'text-gray-200',
      interactive: 'text-gray-400 hover:text-gray-300'
    },
    yellow: {
      filled: 'text-yellow-400',
      empty: 'text-yellow-200',
      interactive: 'text-yellow-300 hover:text-yellow-400'
    },
    blue: {
      filled: 'text-blue-400',
      empty: 'text-blue-200',
      interactive: 'text-blue-300 hover:text-blue-400'
    },
    red: {
      filled: 'text-red-400',
      empty: 'text-red-200',
      interactive: 'text-red-300 hover:text-red-400'
    },
    green: {
      filled: 'text-green-400',
      empty: 'text-green-200',
      interactive: 'text-green-300 hover:text-green-400'
    }
  };

  const colors = colorClasses[kind] || colorClasses.yellow;

  const handleStarClick = (index) => {
    if (!readOnly && onRatingChange) {
      onRatingChange(index);
    }
  };

  const renderStars = () => {
    const stars = [];
    for (let i = 1; i <= maxStars; i++) {
      const isFilled = i <= value;
      const starClassName = [
        sizeClasses[size] || sizeClasses.md,
        isFilled ? colors.filled : colors.empty,
        !readOnly && colors.interactive,
        'cursor-pointer transition-colors duration-150'
      ].filter(Boolean).join(' ');

      stars.push(
        <button
          key={i}
          type="button"
          onClick={() => handleStarClick(i)}
          disabled={readOnly}
          className={starClassName}
          aria-label={`${i} star${i > 1 ? 's' : ''}`}
          role={readOnly ? undefined : 'radio'}
          aria-checked={isFilled}
        >
          <Star fill={isFilled ? 'currentColor' : 'none'} />
        </button>
      );
    }
    return stars;
  };

  const renderHalfStars = () => {
    // If you need half-star support, you can extend this component
    return null;
  };

  const getRatingLabel = () => {
    if (!showLabel) return null;

    const labels = {
      1: 'Poor',
      2: 'Fair',
      3: 'Good',
      4: 'Very Good',
      5: 'Excellent'
    };

    if (value === 0) return 'Not rated';
    if (value <= 2) return 'Needs improvement';
    if (value === 3) return 'Average';
    if (value >= 4) return labels[value];
    return 'Rating';
  };

  return (
    <div
      className={`inline-flex items-center gap-2 ${className}`}
      aria-label={ariaLabel}
    >
      <div className="flex items-center gap-0.5">
        {renderStars()}
        {renderHalfStars()}
      </div>
      {showLabel && (
        <span className="text-sm text-gray-600" aria-hidden="true">
          {getRatingLabel()}
        </span>
      )}
    </div>
  );
}

StarRating.propTypes = {
  /** Current rating value (1-5) */
  value: PropTypes.number,
  /** Maximum number of stars */
  maxStars: PropTypes.number,
  /** Callback when rating changes */
  onRatingChange: PropTypes.func,
  /** Whether the rating is read-only */
  readOnly: PropTypes.bool,
  /** Size of stars ('xs', 'sm', 'md', 'lg', 'xl') */
  size: PropTypes.oneOf(['xs', 'sm', 'md', 'lg', 'xl']),
  /** Color scheme ('default', 'yellow', 'blue', 'red', 'green') */
  kind: PropTypes.oneOf(['default', 'yellow', 'blue', 'red', 'green']),
  /** Whether to show rating label */
  showLabel: PropTypes.bool,
  /** Additional CSS class */
  className: PropTypes.string,
  /** Accessibility label */
  'aria-label': PropTypes.string
};

StarRating.defaultProps = {
  value: 0,
  maxStars: 5,
  readOnly: false,
  size: 'md',
  kind: 'yellow',
  showLabel: true
};

export default StarRating;