import React, { useState, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Briefcase, MapPin, DollarSign, Clock, Star, MessageCircle, Send } from 'lucide-react';
import api from '../api/axios';

export default function JobDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [job, setJob] = useState(null);
  const [ratings, setRatings] = useState([]);
  const [user, setUser] = useState(null);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [status, setStatus] = useState('');

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem('user'));
    setUser(storedUser);
    fetchJob();
    fetchRatings();
  }, [id]);

  const fetchJob = async () => {
    try {
      const response = await api.get(`/jobs/${id}`);
      setJob(response.data);
    } catch (err) {
      console.error('Error fetching job:', err);
    }
  };

  const fetchRatings = async () => {
    try {
      const response = await api.get(`/ratings/job/${id}`);
      setRatings(response.data);
    } catch (err) {
      console.error('Error fetching ratings:', err);
    }
  };

  const handleApply = async () => {
    if (!user) return navigate('/login');
    try {
      // API expects { jobId } and derives candidateId from JWT token
      const response = await api.post('/applications/apply', { jobId: Number(id) });
      setStatus('Applied successfully! Match Score: ' + response.data.matchScore + '%');
    } catch (err) {
      setStatus('Error applying: ' + (err.response?.data || ''));
    }
  };

  const handleRating = async () => {
    if (!user) return navigate('/login');
    try {
      // API derives userId from JWT token, only jobId, rating, and comment from body
      await api.post('/ratings', { jobId: Number(id), rating, comment });
      setComment('');
      fetchRatings();
    } catch (err) {
      console.error('Error submitting rating:', err);
    }
  };

  if (!job) return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center">
      <div className="text-center">
        <div className="w-16 h-16 border-4 border-primary-600 border-t-transparent rounded-full animate-spin mx-auto mb-4" />
        <p className="text-gray-600">Loading job details...</p>
      </div>
    </div>
  );

  const jobTypeColor = job.jobType === 'REMOTE'
    ? 'bg-green-100 text-green-700'
    : 'bg-blue-100 text-blue-700';

  return (
    <div className="min-h-screen bg-gray-50 pb-12">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Back Button */}
        <div className="mb-6">
          <Link
            to="/"
            className="inline-flex items-center gap-2 text-gray-600 hover:text-primary-600 transition-colors"
          >
            <span className="w-8 h-8 flex items-center justify-center bg-gray-100 rounded-lg">
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
              </svg>
            </span>
            Back to Jobs
          </Link>
        </div>

        {/* Job Header Card */}
        <div className="bg-white rounded-2xl shadow-lg border border-gray-100 mb-6">
          <div className="p-6 md:p-8">
            <div className="flex items-start justify-between mb-4">
              <div className="flex-1">
                <h1 className="text-3xl font-bold text-gray-900 mb-2">{job.title}</h1>
                <div className="flex items-center gap-4 text-gray-500 mb-3">
                  <div className="flex items-center gap-1">
                    <MapPin className="w-4 h-4" />
                    <span>{job.location || 'Location not specified'}</span>
                  </div>
                  <div className="flex items-center gap-1">
                    <Clock className="w-4 h-4" />
                    <span>Posted recently</span>
                  </div>
                </div>
              </div>
              <span className={`px-3 py-1 text-sm font-medium rounded-full ${jobTypeColor}`}>
                {job.jobType || 'Full Time'}
              </span>
            </div>

            <div className="bg-gray-50 rounded-xl p-4 mb-6">
              <div className="flex items-center justify-between text-sm">
                <div className="flex items-center gap-2 text-gray-600">
                  <DollarSign className="w-4 h-4" />
                  <span>
                    <span className="font-medium text-gray-900">${job.salaryMin || 'N/A'}</span>
                    {' '} - <span className="font-medium text-gray-900">${job.salaryMax || 'N/A'}</span>
                  </span>
                </div>
                <div className="flex items-center gap-2 text-gray-600">
                  <Clock className="w-4 h-4" />
                  <span>{job.applicationCount || 0} Applications</span>
                </div>
              </div>
            </div>

            <div className="flex items-center gap-3 mb-6">
              {user && user.roles && user.roles.includes('ROLE_CANDIDATE') && (
                <button
                  onClick={handleApply}
                  disabled={status.includes('successfully')}
                  className={`px-6 py-3 rounded-xl font-semibold transition-all duration-200 flex items-center gap-2 ${
                    status.includes('successfully')
                      ? 'bg-green-100 text-green-700 cursor-default'
                      : 'bg-green-600 text-white hover:bg-green-700'
                  }`}
                >
                  <Send className="w-4 h-4" />
                  {status.includes('successfully') ? 'Applied ✓' : 'Apply Now'}
                </button>
              )}
              {!user && (
                <button
                  onClick={() => navigate('/login')}
                  className="px-6 py-3 rounded-xl font-semibold bg-green-600 text-white transition-all duration-200 flex items-center gap-2"
                >
                  <Send className="w-4 h-4" />
                  Apply (Login Required)
                </button>
              )}
              <button className="px-4 py-3 border border-gray-200 rounded-xl hover:bg-gray-50 transition-all duration-200">
                <MessageCircle className="w-4 h-4 mr-2" />
                Message Employer
              </button>
            </div>

            {status && (
              <div className="mb-4 p-3 bg-green-50 text-green-700 rounded-xl text-sm">
                {status}
              </div>
            )}
          </div>
        </div>

        {/* Job Details */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Main Content */}
          <div className="lg:col-span-2 space-y-6">
            {/* Description */}
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h2 className="text-xl font-bold text-gray-900 mb-4 flex items-center gap-2">
                <Briefcase className="w-5 h-5 text-primary-600" />
                Job Description
              </h2>
              <p className="text-gray-600 leading-relaxed whitespace-pre-line">
                {job.description || 'No description available'}
              </p>
            </div>

            {/* Requirements */}
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h2 className="text-xl font-bold text-gray-900 mb-4 flex items-center gap-2">
                <Star className="w-5 h-5 text-primary-600" />
                Requirements
              </h2>
              <p className="text-gray-600 leading-relaxed whitespace-pre-line">
                {job.requirements || 'No requirements listed'}
              </p>
            </div>

            {/* Skills */}
            {job.skillsRequired && (
              <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
                <h2 className="text-xl font-bold text-gray-900 mb-4">Skills Required</h2>
                <div className="flex flex-wrap gap-2">
                  {job.skillsRequired.split(',').map((skill, index) => (
                    <span key={index} className="px-3 py-1 bg-primary-50 text-primary-700 text-sm rounded-full">
                      {skill.trim()}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {/* Ratings Section */}
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h2 className="text-xl font-bold text-gray-900 mb-4 flex items-center gap-2">
                <Star className="w-5 h-5 text-yellow-500" />
                Ratings & Reviews
              </h2>

              <div className="mb-6">
                <div className="flex items-center gap-4">
                  <div className="text-center">
                    <span className="text-3xl font-bold text-yellow-500">
                      {ratings.length > 0
                        ? (ratings.reduce((sum, r) => sum + r.rating, 0) / ratings.length).toFixed(1)
                        : 'N/A'}
                    </span>
                    <p className="text-sm text-gray-500">Average Rating</p>
                  </div>
                  <div className="text-center">
                    <span className="text-2xl font-bold text-gray-900">{ratings.length}</span>
                    <p className="text-sm text-gray-500">Reviews</p>
                  </div>
                </div>
              </div>

              {user && user.roles && user.roles.includes('ROLE_CANDIDATE') && (
                <div className="border-t border-gray-100 pt-4">
                  <h3 className="font-semibold text-gray-900 mb-3">Rate this Job</h3>
                  <div className="space-y-3">
                    <div className="flex items-center gap-1">
                      {[1, 2, 3, 4, 5].map((star) => (
                        <button key={star} onClick={() => setRating(star)}>
                          <Star
                            className="w-5 h-5 cursor-pointer"
                            fill={star <= rating ? '#f59e0b' : '#e5e7eb'}
                          />
                        </button>
                      ))}
                      <span className="text-sm text-gray-500 ml-2">({rating}/5)</span>
                    </div>
                    <textarea
                      value={comment}
                      onChange={(e) => setComment(e.target.value)}
                      placeholder="Share your experience..."
                      className="w-full border border-gray-200 rounded-xl px-3 py-2 focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200"
                      rows="3"
                    />
                    <button
                      onClick={handleRating}
                      className="px-4 py-2 bg-primary-600 text-white rounded-xl hover:bg-primary-700 transition-all duration-200"
                    >
                      Submit Rating
                    </button>
                  </div>
                </div>
              )}

              <div className="mt-6">
                <h4 className="font-medium text-gray-900 mb-3">Recent Reviews</h4>
                {ratings.length === 0 ? (
                  <p className="text-gray-500 text-sm">No reviews yet. Be the first to rate this job!</p>
                ) : (
                  <div className="space-y-3">
                    {ratings.slice(0, 3).map((r, index) => (
                      <div key={r.id || index} className="border-t border-gray-100 pt-3">
                        <div className="flex items-center gap-2 mb-1">
                          <div className="flex items-center">
                            {[1, 2, 3, 4, 5].map((star) => (
                              <Star key={star} className="w-4 h-4" fill={star <= r.rating ? '#f59e0b' : '#e5e7eb'} />
                            ))}
                          </div>
                          <span className="text-sm font-medium text-gray-900">{r.userId}</span>
                        </div>
                        {r.comment && (
                          <p className="text-sm text-gray-600">{r.comment}</p>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>

          {/* Sidebar */}
          <div className="lg:col-span-1">
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h3 className="font-bold text-gray-900 mb-4">Job Details</h3>
              <div className="space-y-3 text-sm">
                <div className="flex justify-between">
                  <span className="text-gray-500">Job Type</span>
                  <span className="font-medium">{job.jobType || 'N/A'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Location</span>
                  <span className="font-medium">{job.location || 'N/A'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Salary</span>
                  <span className="font-medium">${job.salaryMin || 'N/A'} - ${job.salaryMax || 'N/A'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Applications</span>
                  <span className="font-medium">{job.applicationCount || 0}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-500">Match Score</span>
                  <span className="font-medium text-primary-600">{job.matchScore ? `${job.matchScore}%` : 'N/A'}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}