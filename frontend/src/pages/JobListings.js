import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, MapPin, DollarSign, Search, Filter, X, AlertCircle } from 'lucide-react';
import api from '../api/axios';

export default function JobListings() {
  const [jobs, setJobs] = useState([]);
  const [filters, setFilters] = useState({ title: '', location: '', jobType: '', minSalary: '' });
  const [showFilters, setShowFilters] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchJobs = async (query = {}) => {
    setIsLoading(true);
    setError(null);
    try {
      const response = await api.get('/jobs/search', {
        params: {
          title: query.title || undefined,
          location: query.location || undefined,
          jobType: query.jobType || undefined,
          minSalary: query.minSalary || undefined
        }
      });
      setJobs(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      console.error('Error fetching jobs:', err);
      setError('Unable to load jobs. Please check the backend connection.');
      setJobs([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchJobs(filters);
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    fetchJobs(filters);
  };

  const clearFilters = () => {
    setFilters({ title: '', location: '', jobType: '', minSalary: '' });
    setJobs([]);
    setError(null);
  };

  const hasActiveFilters = Object.values(filters).some(v => v !== '');

  // Show loading state
  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="w-12 h-12 border-4 border-primary-600 border-t-transparent rounded-full animate-spin mx-auto mb-4" />
          <p className="text-gray-600">Loading jobs...</p>
        </div>
      </div>
    );
  }

  // Show error state
  if (error) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center max-w-md mx-auto p-6">
          <AlertCircle className="w-12 h-12 mx-auto text-red-500 mb-4" />
          <h3 className="text-xl font-semibold text-gray-900 mb-2">Unable to load jobs</h3>
          <p className="text-gray-600 mb-4">{error}</p>
          <button
            onClick={() => fetchJobs(filters)}
            className="px-4 py-2 bg-primary-600 text-white rounded-xl hover:bg-primary-700 transition-colors"
          >
            Retry
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Hero Section */}
        <div className="text-center mb-12">
          <h1 className="text-4xl md:text-5xl font-bold text-gray-900 mb-4">
            Find Your{' '}
            <span className="text-primary-600 bg-gradient-to-r from-primary-600 to-primary-500 bg-clip-text text-transparent">
              Dream Job
            </span>
          </h1>
          <p className="text-xl text-gray-600 max-w-2xl mx-auto">
            Discover thousands of job opportunities from top companies and startups
          </p>
        </div>

        {/* Search Section */}
        <div className="mb-8">
          <form onSubmit={handleSearch} className="space-y-4">
            {/* Quick Search */}
            <div className="flex flex-col sm:flex-row gap-3">
              <div className="relative flex-1">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
                <input
                  type="text"
                  placeholder="Search by job title, keywords..."
                  value={filters.title}
                  onChange={(e) => setFilters({ ...filters, title: e.target.value })}
                  className="w-full pl-10 pr-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200"
                />
              </div>

              <div className="relative flex-1">
                <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
                <input
                  type="text"
                  placeholder="Location or remote..."
                  value={filters.location}
                  onChange={(e) => setFilters({ ...filters, location: e.target.value })}
                  className="w-full pl-10 pr-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200"
                />
              </div>

              <button
                type="submit"
                className="px-6 py-3 bg-gradient-to-r from-primary-600 to-primary-500 text-white font-semibold rounded-xl hover:from-primary-700 hover:to-primary-600 transition-all duration-200 flex items-center justify-center gap-2"
              >
                <Search className="w-5 h-5" />
                Search
              </button>

              <button
                type="button"
                onClick={() => setShowFilters(!showFilters)}
                className="px-4 py-3 border border-gray-200 rounded-xl hover:bg-white transition-all duration-200"
              >
                <Filter className="w-5 h-5" />
              </button>
            </div>

            {/* Advanced Filters */}
            {showFilters && (
              <div className="bg-white p-6 rounded-2xl shadow-lg border border-gray-100">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">Job Type</label>
                    <select
                      value={filters.jobType}
                      onChange={(e) => setFilters({ ...filters, jobType: e.target.value })}
                      className="w-full border border-gray-200 rounded-xl px-3 py-2 focus:ring-2 focus:ring-primary-500 transition-all duration-200"
                    >
                      <option value="">All Types</option>
                      <option value="FULL_TIME">Full Time</option>
                      <option value="PART_TIME">Part Time</option>
                      <option value="CONTRACT">Contract</option>
                      <option value="REMOTE">Remote</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">Min Salary</label>
                    <input
                      type="number"
                      placeholder="50000"
                      value={filters.minSalary}
                      onChange={(e) => setFilters({ ...filters, minSalary: e.target.value })}
                      className="w-full border border-gray-200 rounded-xl px-3 py-2 focus:ring-2 focus:ring-primary-500 transition-all duration-200"
                    />
                  </div>
                </div>
              </div>
            )}
          </form>
        </div>

        {/* Active Filters Bar */}
        {hasActiveFilters && (
          <div className="flex items-center gap-2 mb-6 bg-white p-3 rounded-xl shadow-sm border border-gray-100">
            <Filter className="w-4 h-4 text-gray-500" />
            <span className="text-sm font-medium text-gray-700">Active Filters:</span>
            {filters.title && (
              <span className="px-3 py-1 bg-primary-50 text-primary-700 text-sm rounded-full">
                {filters.title}
              </span>
            )}
            {filters.location && (
              <span className="px-3 py-1 bg-primary-50 text-primary-700 text-sm rounded-full">
                {filters.location}
              </span>
            )}
            <button
              onClick={clearFilters}
              className="ml-auto p-1 hover:bg-gray-100 rounded-full"
            >
              <X className="w-4 h-4 text-gray-500" />
            </button>
          </div>
        )}

        {/* Results Section */}
        <div className="mb-4 flex justify-between items-center">
          <h2 className="text-2xl font-bold text-gray-900">
            {Array.isArray(jobs) ? `${jobs.length} Job${jobs.length !== 1 ? 's' : ''} Found` : '0 Jobs Found'}
          </h2>
        </div>

        {/* Job Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {Array.isArray(jobs) && jobs.map((job) => (
            <div key={job.id} className="bg-white rounded-2xl shadow-sm hover:shadow-md transition-all duration-200 border border-gray-100 overflow-hidden">
              <div className="p-6">
                <div className="flex items-start justify-between mb-3">
                  <div className="w-12 h-12 bg-primary-100 rounded-xl flex items-center justify-center">
                    <Briefcase className="w-6 h-6 text-primary-600" />
                  </div>
                  <span className={`px-2 py-1 text-xs font-medium rounded-full ${job.jobType === 'REMOTE'
                    ? 'bg-green-100 text-green-700'
                    : 'bg-blue-100 text-blue-700'}`}>
                    {job.jobType || 'Full Time'}
                  </span>
                </div>

                <h3 className="text-xl font-bold text-gray-900 mb-2 line-clamp-2">
                  <Link to={`/jobs/${job.id}`} className="hover:text-primary-600 transition-colors">
                    {job.title}
                  </Link>
                </h3>

                <p className="text-gray-600 text-sm mb-3 line-clamp-2">
                  {job.description || job.requirements || 'No description available'}
                </p>

                <div className="flex flex-wrap items-center gap-3 text-sm text-gray-500 mb-4">
                  <div className="flex items-center gap-1">
                    <MapPin className="w-4 h-4" />
                    <span>{job.location || 'N/A'}</span>
                  </div>
                  <div className="flex items-center gap-1">
                    <DollarSign className="w-4 h-4" />
                    <span>${job.salaryMin ? job.salaryMin.toLocaleString() : 'N/A'} - ${job.salaryMax ? job.salaryMax.toLocaleString() : 'N/A'}</span>
                  </div>
                </div>

                <div className="flex justify-between items-center pt-4 border-t border-gray-50">
                  <span className="text-sm text-gray-500">
                    Applications: {job.applicationCount || 0}
                  </span>
                  <span className="text-sm font-medium text-yellow-600">
                    Rating: {job.averageRating ? job.averageRating.toFixed(1) : 'N/A'}
                  </span>
                </div>
              </div>
            </div>
          ))}
        </div>

        {(!Array.isArray(jobs) || jobs.length === 0) && !isLoading && (
          <div className="text-center py-20 bg-white rounded-2xl">
            <Briefcase className="w-16 h-16 mx-auto text-gray-300 mb-4" />
            <h3 className="text-xl font-semibold text-gray-900 mb-2">No jobs found</h3>
            <p className="text-gray-500 mb-4">Try adjusting your search or filters</p>
            <button
              onClick={clearFilters}
              className="px-4 py-2 bg-primary-600 text-white rounded-xl hover:bg-primary-700 transition-colors"
            >
              Clear all filters
            </button>
          </div>
        )}
      </div>
    </div>
  );
}