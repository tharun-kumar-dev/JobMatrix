import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FileText, Clock, CheckCircle, XCircle, Trash2, Lock } from 'lucide-react';
import api from '../api/axios';

const statusColors = {
  APPLIED: 'bg-blue-100 text-blue-700',
  UNDER_REVIEW: 'bg-yellow-100 text-yellow-700',
  SHORTLISTED: 'bg-purple-100 text-purple-700',
  INTERVIEWED: 'bg-indigo-100 text-indigo-700',
  ACCEPTED: 'bg-green-100 text-green-700',
  REJECTED: 'bg-red-100 text-red-600'
};

const statusIcons = {
  APPLIED: <FileText className="w-4 h-4" />,
  UNDER_REVIEW: <Clock className="w-4 h-4" />,
  SHORTLISTED: <CheckCircle className="w-4 h-4" />,
  INTERVIEWED: <Clock className="w-4 h-4" />,
  ACCEPTED: <CheckCircle className="w-4 h-4" />,
  REJECTED: <XCircle className="w-4 h-4" />
};

export default function Applications() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [applications, setApplications] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [accessDenied, setAccessDenied] = useState(false);

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem('user'));
    if (!storedUser) {
      navigate('/login', { replace: true });
      return;
    }
    // Only candidates can view their applications
    if (!storedUser.roles?.includes('ROLE_CANDIDATE')) {
      setAccessDenied(true);
      return;
    }
    setUser(storedUser);
    // Pass the id explicitly: React state updates are async, so `user` is
    // still null here and relying on it would skip the fetch entirely.
    fetchApplications(storedUser.userId);
  }, [navigate]);

  if (accessDenied) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="max-w-md mx-auto px-4 text-center">
          <div className="w-16 h-16 mx-auto mb-4 bg-red-100 rounded-full flex items-center justify-center">
            <Lock className="w-8 h-8 text-red-600" />
          </div>
          <h1 className="text-2xl font-bold text-gray-900 mb-2">Access Denied</h1>
          <p className="text-gray-600 mb-6">Only candidates can view their applications.</p>
          <button
            onClick={() => navigate('/')}
            className="px-6 py-3 bg-primary-600 text-white rounded-xl hover:bg-primary-700 transition-colors"
          >
            Back to Jobs
          </button>
        </div>
      </div>
    );
  }

  const fetchApplications = async (candidateId) => {
    if (!candidateId) return;
    setIsLoading(true);
    try {
      const response = await api.get(`/applications/candidate/${candidateId}`);
      setApplications(response.data);
    } catch (err) {
      console.error('Error fetching applications:', err);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="w-12 h-12 border-4 border-primary-600 border-t-transparent rounded-full animate-spin mx-auto mb-4" />
          <p className="text-gray-600">Loading applications...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 pb-12">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">My Applications</h1>
            <p className="text-gray-600">Track your job applications and their status</p>
          </div>
        </div>

        {/* Applications List */}
        {applications.length === 0 ? (
          <div className="text-center py-20 bg-white rounded-2xl shadow-sm">
            <div className="w-20 h-20 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
              <FileText className="w-10 h-10 text-gray-400" />
            </div>
            <h3 className="text-xl font-semibold text-gray-900 mb-2">No Applications Yet</h3>
            <p className="text-gray-600 mb-6">You haven't applied to any jobs yet</p>
            <Link
              to="/"
              className="inline-block px-6 py-3 bg-gradient-to-r from-primary-600 to-primary-500 text-white font-semibold rounded-xl hover:from-primary-700 hover:to-primary-600 transition-all duration-200"
            >
              Browse Jobs
            </Link>
          </div>
        ) : (
          <div className="space-y-4">
            {applications.map((app) => (
              <div key={app.id} className="bg-white rounded-2xl shadow-sm border border-gray-100 hover:shadow-md transition-all duration-200">
                <div className="p-6">
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <h3 className="text-lg font-bold text-gray-900 mb-2">
                        <Link to={`/jobs/${app.jobId}`} className="hover:text-primary-600 transition-colors">
                          Job #{app.jobId}
                        </Link>
                      </h3>
                      <div className="flex items-center gap-4 text-sm text-gray-500 mb-3">
                        <div className="flex items-center gap-1">
                          <Clock className="w-4 h-4" />
                          <span>Applied: {new Date(app.appliedAt).toLocaleDateString()}</span>
                        </div>
                        {app.matchScore && (
                          <div className="flex items-center gap-1">
                            <span className="font-medium text-primary-600">{app.matchScore.toFixed(1)}% Match</span>
                          </div>
                        )}
                      </div>
                      <div className="flex items-center gap-3 mb-4">
                        <span className={`px-3 py-1 rounded-full text-xs font-medium ${statusColors[app.status] || statusColors.APPLIED}`}>
                          {statusIcons[app.status]}
                          <span className="ml-1">{app.status || 'APPLIED'}</span>
                        </span>
                      </div>
                    </div>
                    <button
                      className="p-2 text-gray-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition-all duration-200"
                      onClick={() => console.log('Delete application', app.id)}
                    >
                      <Trash2 className="w-5 h-5" />
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Stats */}
        <div className="mt-8 grid grid-cols-2 md:grid-cols-4 gap-4">
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-blue-600">{applications.length}</span>
            <p className="text-sm text-gray-500">Total</p>
          </div>
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-yellow-600">
              {applications.filter(a => a.status === 'APPLIED' || a.status === 'UNDER_REVIEW').length}
            </span>
            <p className="text-sm text-gray-500">Applied</p>
          </div>
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-green-600">
              {applications.filter(a => a.status === 'ACCEPTED').length}
            </span>
            <p className="text-sm text-gray-500">Offers</p>
          </div>
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-purple-600">
              {applications.filter(a => a.status === 'SHORTLISTED' || a.status === 'INTERVIEWED').length}
            </span>
            <p className="text-sm text-gray-500">Interviews</p>
          </div>
        </div>
      </div>
    </div>
  );
}