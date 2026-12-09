import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FileText, Clock, CheckCircle, XCircle, Briefcase, User, Download, MapPin, Lock, Trash2 } from 'lucide-react';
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

export default function EmployerDashboard() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [employerProfile, setEmployerProfile] = useState(null);
  const [jobs, setJobs] = useState([]);
  const [applications, setApplications] = useState([]);
  const [allApplications, setAllApplications] = useState([]);
  const [selectedJob, setSelectedJob] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [updatingStatus, setUpdatingStatus] = useState(null);
  const [message, setMessage] = useState('');
  const [accessDenied, setAccessDenied] = useState(false);
  const [deletingJob, setDeletingJob] = useState(null);

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem('user'));
    if (!storedUser) {
      navigate('/login', { replace: true });
      return;
    }

    if (!storedUser.roles?.includes('ROLE_EMPLOYER')) {
      setAccessDenied(true);
      return;
    }

    setUser(storedUser);
    // Pass the id explicitly: React state updates are async, so `user` is
    // still null here and relying on it would hit /jobs/employer/undefined.
    fetchEmployerProfile(storedUser.userId);
  }, [navigate]);

  // Load applications whenever the selected job changes. Declared here, above
  // the accessDenied early return, so all hooks run unconditionally.
  useEffect(() => {
    if (selectedJob) {
      fetchJobApplications(selectedJob.id).then(apps => setApplications(apps));
    }
  }, [selectedJob]);

  if (accessDenied) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="max-w-md mx-auto px-4 text-center">
          <div className="w-16 h-16 mx-auto mb-4 bg-red-100 rounded-full flex items-center justify-center">
            <Lock className="w-8 h-8 text-red-600" />
          </div>
          <h1 className="text-2xl font-bold text-gray-900 mb-2">Access Denied</h1>
          <p className="text-gray-600 mb-6">Only employers can access the employer dashboard.</p>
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

  const fetchEmployerProfile = async (employerId) => {
    try {
      const response = await api.get(`/profiles/employer/${employerId}`);
      setEmployerProfile(response.data);
      fetchJobs(employerId);
    } catch (err) {
      console.error('Error fetching employer profile:', err);
      fetchJobs(employerId);
    }
  };

  const fetchJobs = async (employerId) => {
    setIsLoading(true);
    try {
      // Fetch only the jobs posted by THIS employer (new dedicated endpoint).
      // This avoids the old approach of loading every active job and filtering
      // client-side, which silently returned nothing when the stored user id
      // didn't match the employer_id on the job rows.
      const response = await api.get(`/jobs/employer/${employerId}`);
      const employerJobs = response.data || [];
      setJobs(employerJobs);

      // Load applications for every job the employer posted, so the stats
      // reflect applicants across all listings, not just the selected one.
      const allApps = [];
      for (const job of employerJobs) {
        const apps = await fetchJobApplications(job.id);
        allApps.push(...apps);
      }
      setAllApplications(allApps);

      // If no job selected, select the first one by default
      if (employerJobs.length > 0 && !selectedJob) {
        setSelectedJob(employerJobs[0]);
      }
    } catch (err) {
      console.error('Error fetching jobs:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const fetchJobApplications = async (jobId) => {
    try {
      // Use the new endpoint that includes candidate details
      const response = await api.get(`/applications/job/${jobId}/candidates`);
      return response.data || [];
    } catch (err) {
      console.error('Error fetching job applications:', err);
      return [];
    }
  };

  const viewJobApplications = async (jobId) => {
    setIsLoading(true);
    try {
      const jobApps = await fetchJobApplications(jobId);
      setApplications(jobApps);
      setSelectedJob(jobs.find(j => j.id === jobId));
    } catch (err) {
      console.error('Error loading applications:', err);
    } finally {
      setIsLoading(false);
    }
  };

  const refreshAllApplications = async () => {
    // Re-fetch applications for every posted job so the overview stats stay
    // accurate after a status change.
    const allApps = [];
    for (const job of jobs) {
      const apps = await fetchJobApplications(job.id);
      allApps.push(...apps);
    }
    setAllApplications(allApps);
  };

  const handleStatusUpdate = async (appId, newStatus) => {
    setUpdatingStatus(appId);
    setMessage('');
    try {
      await api.put(`/applications/${appId}/status?status=${newStatus}`);
      setMessage(`Application status updated to ${newStatus}`);
      // Refresh the selected job's applications list and the overview stats
      if (selectedJob) {
        const updatedApps = await fetchJobApplications(selectedJob.id);
        setApplications(updatedApps);
      }
      await refreshAllApplications();
    } catch (err) {
      console.error('Error updating status:', err);
      setMessage('Error updating status');
    } finally {
      setUpdatingStatus(null);
    }
  };

  const downloadResume = async (resumePath, candidateName) => {
    try {
      if (!resumePath) {
        alert('No resume available for this candidate');
        return;
      }

      // Download the resume file - use the same API base as axios for consistency
      const response = await fetch(resumePath.startsWith('http') ? resumePath : `${api.defaults.baseURL.replace('/api', '')}/${resumePath}`);
      if (!response.ok) {
        alert('Could not download resume');
        return;
      }

      const blob = await response.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${candidateName?.replace(/\s+/g, '_') || 'resume'}.pdf`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
    } catch (err) {
      console.error('Error downloading resume:', err);
      alert('Error downloading resume');
    }
  };

  const handleDeleteJob = async (jobId) => {
    if (!window.confirm('Are you sure you want to delete this job? This action cannot be undone.')) {
      return;
    }
    setDeletingJob(jobId);
    setMessage('');
    try {
      await api.delete(`/jobs/${jobId}`);
      setMessage('Job deleted successfully');
      // Refresh the jobs list
      if (user) {
        fetchJobs(user.userId);
      }
      // Clear selected job if it was the one deleted
      if (selectedJob?.id === jobId) {
        setSelectedJob(null);
        setApplications([]);
      }
    } catch (err) {
      console.error('Error deleting job:', err);
      setMessage('Error deleting job: ' + (err.response?.data || err.message));
    } finally {
      setDeletingJob(null);
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="w-12 h-12 border-4 border-primary-600 border-t-transparent rounded-full animate-spin mx-auto mb-4" />
          <p className="text-gray-600">Loading employer dashboard...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Employer Dashboard</h1>
            <p className="text-gray-600 mt-1">
              {employerProfile?.companyName || 'Welcome'} - Manage job listings and applications
            </p>
          </div>
          <Link
            to="/post-job"
            className="inline-flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-primary-600 to-primary-500 text-white rounded-xl hover:from-primary-700 hover:to-primary-600 transition-all duration-200"
          >
            <Briefcase className="w-4 h-4" />
            Post New Job
          </Link>
        </div>

        {message && (
          <div className="mb-6 p-4 bg-green-50 border border-green-200 rounded-xl flex items-center gap-3">
            <CheckCircle className="w-5 h-5 text-green-600" />
            <p className="text-sm text-green-700">{message}</p>
          </div>
        )}

        {/* Stats Overview */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-primary-600">{jobs.length}</span>
            <p className="text-sm text-gray-500">Jobs Posted</p>
          </div>
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-blue-600">{allApplications.length}</span>
            <p className="text-sm text-gray-500">Total Applications</p>
          </div>
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-yellow-600">
              {allApplications.filter(a => ['APPLIED', 'UNDER_REVIEW'].includes(a.status)).length}
            </span>
            <p className="text-sm text-gray-500">Under Review</p>
          </div>
          <div className="bg-white p-4 rounded-xl text-center border border-gray-100">
            <span className="text-2xl font-bold text-green-600">
              {allApplications.filter(a => a.status === 'SHORTLISTED' || a.status === 'INTERVIEWED' || a.status === 'ACCEPTED').length}
            </span>
            <p className="text-sm text-gray-500">In Pipeline</p>
          </div>
        </div>

        {/* Jobs Section */}
        <div className="mb-6">
          <h2 className="text-2xl font-bold text-gray-900 mb-4">Your Jobs</h2>
          {jobs.length === 0 ? (
            <div className="bg-white rounded-2xl p-8 text-center border border-gray-100">
              <Briefcase className="w-12 h-12 mx-auto text-gray-300 mb-4" />
              <h3 className="text-xl font-semibold text-gray-900 mb-2">No jobs posted yet</h3>
              <p className="text-gray-600 mb-4">Post your first job to see applicants here</p>
              <Link
                to="/post-job"
                className="inline-block px-4 py-2 bg-primary-600 text-white rounded-xl hover:bg-primary-700 transition-colors"
              >
                Post a Job
              </Link>
            </div>
          ) : (
            <div className="space-y-4">
              {jobs.map(job => (
                <div key={job.id} className="bg-white rounded-2xl shadow-sm border border-gray-100">
                  <div className="p-6">
                    <div className="flex items-start justify-between mb-4">
                      <div>
                        <h3 className="text-xl font-bold text-gray-900">{job.title}</h3>
                        <p className="text-gray-500 text-sm mt-1">{job.description?.substring(0, 100)}...</p>
                      </div>
                      <span className="px-3 py-1 text-sm font-medium rounded-full bg-blue-100 text-blue-700">
                        {job.jobType || 'Full Time'}
                      </span>
                    </div>

                    <div className="flex items-center gap-4 text-sm text-gray-500 mb-4">
                      <MapPin className="w-4 h-4" />
                      <span>{job.location || 'Location not specified'}</span>
                      <span>•</span>
                      <span>Applications: {job.applicationCount || 0}</span>
                      <span>•</span>
                      {job.salaryMin && (
                        <span>Salary: ${job.salaryMin?.toLocaleString()} - ${job.salaryMax?.toLocaleString()}</span>
                      )}
                    </div>

                    <div className="flex gap-3 pt-4 border-t border-gray-100">
                      <button
                        onClick={() => viewJobApplications(job.id)}
                        className={`flex-1 px-4 py-2 text-center rounded-xl transition-colors ${
                          selectedJob?.id === job.id
                            ? 'bg-primary-600 text-white'
                            : 'text-primary-600 bg-primary-50 border border-primary-200 hover:bg-primary-100'
                        }`}
                      >
                        View Applications ({job.applicationCount || 0})
                      </button>
                      <Link
                        to={`/jobs/${job.id}`}
                        className="flex-1 px-4 py-2 text-center text-gray-700 bg-gray-50 border border-gray-200 rounded-xl hover:bg-gray-100 transition-colors"
                      >
                        Edit Job
                      </Link>
                      <button
                        onClick={() => handleDeleteJob(job.id)}
                        disabled={deletingJob === job.id}
                        className="px-4 py-2 text-center text-red-600 bg-red-50 border border-red-200 rounded-xl hover:bg-red-100 transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
                      >
                        {deletingJob === job.id ? (
                          <div className="w-4 h-4 border-2 border-red-600 border-t-transparent rounded-full animate-spin" />
                        ) : (
                          <Trash2 className="w-4 h-4" />
                        )}
                        <span>{deletingJob === job.id ? 'Deleting...' : 'Delete'}</span>
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Applications Section (when job selected) */}
        {selectedJob && applications.length > 0 && (
          <div className="bg-white rounded-2xl border border-gray-100">
            <div className="p-6 border-b border-gray-100">
              <h2 className="text-xl font-bold text-gray-900">
                Applications for "{selectedJob.title}"
              </h2>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Candidate</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Email</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Phone</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Applied</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Match Score</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Title</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Skills</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Resume</th>
                    <th className="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {applications.map(app => (
                    <tr key={app.id}>
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2">
                          <User className="w-4 h-4 text-gray-400" />
                          <span className="font-medium text-gray-900">
                            {app.candidateName || `Candidate ${app.candidateId}`}
                          </span>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">
                        {app.candidateEmail || 'N/A'}
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">
                        {app.candidatePhone || 'N/A'}
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">
                        {new Date(app.appliedAt).toLocaleDateString()}
                      </td>
                      <td className="px-4 py-3">
                        <span className="font-medium text-primary-600">{app.matchScore?.toFixed(1)}%</span>
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">
                        {app.candidateTitle || 'N/A'}
                      </td>
                      <td className="px-4 py-3">
                        <div className="flex flex-wrap gap-1">
                          {app.candidateSkills ? (
                            app.candidateSkills.split(',').map((skill, idx) => (
                              <span key={idx} className="px-2 py-1 bg-gray-100 text-gray-600 text-xs rounded">
                                {skill.trim()}
                              </span>
                            ))
                          ) : (
                            'N/A'
                          )}
                        </div>
                      </td>
                      <td className="px-4 py-3">
                        {app.resumePath ? (
                          <button
                            onClick={() => downloadResume(app.resumePath, app.candidateName)}
                            className="p-1 text-primary-600 hover:bg-primary-50 rounded"
                            title="Download Resume"
                          >
                            <Download className="w-4 h-4" />
                          </button>
                        ) : (
                          <span className="text-gray-400 text-sm">N/A</span>
                        )}
                      </td>
                      <td className="px-4 py-3">
                        <div className="flex gap-2 justify-end">
                          <select
                            value={app.status || 'APPLIED'}
                            onChange={(e) => handleStatusUpdate(app.id, e.target.value)}
                            className="text-sm border border-gray-200 rounded px-2 py-1"
                            disabled={updatingStatus === app.id}
                          >
                            <option value="APPLIED">Applied</option>
                            <option value="UNDER_REVIEW">Under Review</option>
                            <option value="SHORTLISTED">Shortlisted</option>
                            <option value="INTERVIEWED">Interviewed</option>
                            <option value="ACCEPTED">Accepted</option>
                            <option value="REJECTED">Rejected</option>
                          </select>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {selectedJob && applications.length === 0 && (
          <div className="bg-white rounded-2xl p-8 text-center border border-gray-100">
            <p className="text-gray-600">No applications yet for "{selectedJob.title}"</p>
          </div>
        )}

        <div className="mt-8">
          <button
            onClick={() => {
              setSelectedJob(null);
              setApplications([]);
            }}
            className="text-gray-600 hover:text-gray-900"
          >
            ← Back to Jobs
          </button>
        </div>
      </div>
    </div>
  );
}