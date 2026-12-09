import { toast } from 'react-hot-toast';

/**
 * Error handling utility for API errors.
 * Provides consistent error messages and user feedback across the application.
 */
export const ErrorHandler = {
  /**
   * Handle an API error and display appropriate message to user.
   * @param {Error} error - The error object from axios or fetch
   * @param {string} defaultMessage - Default message to show if error cannot be parsed
   * @returns {string|null} The error message
   */
  handle(error, defaultMessage = 'An unexpected error occurred') {
    let message = defaultMessage;

    if (error.response) {
      // Server responded with error status
      const { status, data } = error.response;

      if (typeof data === 'object' && data !== null) {
        // Handle different backend response formats
        if (data.message) {
          message = data.message;
        } else if (data.error) {
          message = data.error;
        } else if (Array.isArray(data.errors)) {
          message = data.errors.join('\n');
        }
      } else if (typeof data === 'string') {
        message = data;
      }

      // Handle specific HTTP status codes
      switch (status) {
        case 400:
          message = message || 'Bad request. Please check your input.';
          break;
        case 401:
          message = message || 'Authentication required. Please log in.';
          break;
        case 403:
          message = message || 'Access denied. You do not have permission.';
          break;
        case 404:
          message = message || 'Resource not found.';
          break;
        case 409:
          message = message || 'Conflict. The resource may already exist.';
          break;
        case 422:
          message = message || 'Validation error. Please check your input.';
          break;
        case 429:
          message = message || 'Too many requests. Please try again later.';
          break;
        case 500:
          message = message || 'Server error. Please try again later.';
          break;
        case 502:
          message = message || 'Bad gateway. The server is temporarily unavailable.';
          break;
        case 503:
          message = message || 'Service unavailable. Please try again later.';
          break;
        default:
          break;
      }
    } else if (error.request) {
      // Network error - request made but no response received
      message = 'Network error. Please check your internet connection.';
    } else if (error.message) {
      // Error thrown during request setup
      message = error.message;
    }

    return message;
  },

  /**
   * Show a toast notification for the error.
   * @param {Error} error - The error object
   * @param {string} defaultMessage - Default message if error cannot be parsed
   * @param {Object} options - Toast options (duration, position, etc.)
   * @returns {string|null} The error message
   */
  toast(error, defaultMessage = 'An unexpected error occurred', options = {}) {
    const message = this.handle(error, defaultMessage);

    if (message) {
      toast.error(message, {
        duration: 5000,
        position: 'top-right',
        ...options
      });
    }

    return message;
  },

  /**
   * Log error to console and optionally show toast.
   * Useful for debugging while providing user feedback.
   * @param {Error} error - The error object
   * @param {string} context - Context for the error log
   * @param {boolean} showToast - Whether to show a toast notification
   * @returns {string|null} The error message
   */
  log(error, context = 'API Error', showToast = true) {
    console.error(`[${context}]`, error);

    if (showToast) {
      return this.toast(error);
    }

    return this.handle(error);
  }
};

/**
 * Convenience function for handling errors.
 * @param {Error} error - The error object
 * @param {string} defaultMessage - Default message
 * @returns {string|null} The error message
 */
export const handleError = (error, defaultMessage = 'An unexpected error occurred') => {
  return ErrorHandler.handle(error, defaultMessage);
};

/**
 * Convenience function for showing error toast.
 * @param {Error} error - The error object
 * @param {string} defaultMessage - Default message
 * @returns {string|null} The error message
 */
export const showErrorToast = (error, defaultMessage = 'An unexpected error occurred') => {
  return ErrorHandler.toast(error, defaultMessage);
};

/**
 * Format error message for display.
 * @param {Error|Object|string} error - The error
 * @param {string} defaultMessage - Default message
 * @returns {string} Formatted error message
 */
export const formatErrorMessage = (error, defaultMessage = 'An unexpected error occurred') => {
  if (typeof error === 'string') {
    return error;
  }

  if (error && typeof error === 'object') {
    if (error.response?.data?.message) {
      return error.response.data.message;
    }
    if (error.response?.data?.error) {
      return error.response.data.error;
    }
    if (error.message) {
      return error.message;
    }
  }

  return defaultMessage;
};

export default ErrorHandler;