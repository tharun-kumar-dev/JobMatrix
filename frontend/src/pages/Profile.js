import React, { useState, useEffect } from 'react';
import { Save, Edit, User, MapPin, Phone, Mail, FileText, Upload, Check, Download, Lock } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';

export default function Profile() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [candidate, setCandidate] = useState(null);
  const [employer, setEmployer] = useState(null);
  const [edit, setEdit] = useState(true); // Start with edit mode for new profiles
  const [form, setForm] = useState({});
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');
  const [accessDenied, setAccessDenied] = useState(false);

  // Resume upload state
  const [selectedFile, setSelectedFile] = useState(null);
  const [isUploading, setIsUploading] = useState(false);
  const fileInputRef = React.useRef(null);
  const fileInputRefEdit = React.useRef(null);

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem('user'));
    if (!storedUser) {
      // User not logged in, redirect to login
      navigate('/login', { replace: true });
      return;
    }
    // Check if user has a valid role for profile access
    if (!storedUser.roles?.includes('ROLE_CANDIDATE') && !storedUser.roles?.includes('ROLE_EMPLOYER')) {
      setAccessDenied(true);
      return;
    }
    setUser(storedUser);
    fetchProfile(storedUser);
  }, [navigate]);

  if (accessDenied) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="max-w-md mx-auto px-4 text-center">
          <div className="w-16 h-16 mx-auto mb-4 bg-red-100 rounded-full flex items-center justify-center">
            <Lock className="w-8 h-8 text-red-600" />
          </div>
          <h1 className="text-2xl font-bold text-gray-900 mb-2">Access Denied</h1>
          <p className="text-gray-600 mb-6">Invalid user role for profile access.</p>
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

  const fetchProfile = async (userData) => {
    if (userData.roles && userData.roles.includes('ROLE_CANDIDATE')) {
      try {
        const response = await api.get(`/profiles/candidate/${userData.userId}`);
        setCandidate(response.data || null);
        setForm(response.data || {
          fullName: '',
          title: '',
          phone: '',
          skills: '',
          yearsExperience: 0
        });
        // If profile has data, show in view mode
        if (response.data && response.data.fullName) {
          setEdit(false);
        }
      } catch (err) {
        // Profile not found, create default form
        setForm({
          fullName: '',
          title: '',
          phone: '',
          skills: '',
          yearsExperience: 0
        });
        setEdit(true);
      }
    } else if (userData.roles && userData.roles.includes('ROLE_EMPLOYER')) {
      try {
        const response = await api.get(`/profiles/employer/${userData.userId}`);
        setEmployer(response.data || null);
        setForm(response.data || {
          companyName: '',
          website: '',
          industry: '',
          location: '',
          description: ''
        });
        // If profile has data, show in view mode
        if (response.data && response.data.companyName) {
          setEdit(false);
        }
      } catch (err) {
        // Profile not found, create default form
        setForm({
          companyName: '',
          website: '',
          industry: '',
          location: '',
          description: ''
        });
        setEdit(true);
      }
    }
  };

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSave = async () => {
    setSaving(true);
    setMessage('');
    try {
      if (candidate) {
        await api.put(`/profiles/candidate/${user.userId}`, form);
        setCandidate(form);
        setMessage('Profile updated successfully!');
      } else if (employer) {
        await api.put(`/profiles/employer/${user.userId}`, form);
        setEmployer(form);
        setMessage('Profile updated successfully!');
      } else {
        // New profile - create it
        if (user.roles.includes('ROLE_CANDIDATE')) {
          const response = await api.put(`/profiles/candidate/${user.userId}`, form);
          setCandidate(response.data || form);
          setMessage('Profile created successfully!');
        } else if (user.roles.includes('ROLE_EMPLOYER')) {
          const response = await api.put(`/profiles/employer/${user.userId}`, form);
          setEmployer(response.data || form);
          setMessage('Profile created successfully!');
        }
      }
      setEdit(false);
    } catch (err) {
      setMessage('Failed to update profile: ' + (err.response?.data || err.message));
    } finally {
      setSaving(false);
    }
  };

  const handleFileSelect = (e) => {
    const file = e.target.files[0];
    if (!file) return;

    // Validate file type
    const allowedTypes = ['application/pdf', 'application/msword',
                          'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
    if (!allowedTypes.includes(file.type)) {
      setMessage('Invalid file type. Only PDF, DOC, and DOCX files are allowed.');
      return;
    }

    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
      setMessage('File size exceeds maximum limit of 5MB');
      return;
    }

    setSelectedFile(file);
    setMessage(`Selected: ${file.name} (${(file.size / 1024).toFixed(1)} KB)`);
  };

  const handleUploadResume = async () => {
    if (!selectedFile || !user) return;

    setIsUploading(true);
    setMessage('');

    const formData = new FormData();
    formData.append('file', selectedFile);

    try {
      // IMPORTANT: We override Content-Type to undefined so axios doesn't set
      // 'Content-Type: application/json' which would break multipart uploads.
      // The browser will automatically set 'multipart/form-data; boundary=...'
      const response = await api.post(`/profiles/candidate/${user.userId}/resume`, formData, {
        headers: {
          'Content-Type': undefined
        }
      });
      setCandidate(response.data);
      setSelectedFile(null);
      setMessage('Resume uploaded successfully!');
    } catch (err) {
      console.error('Upload failed:', err);
      const errorMsg = err.response?.data || err.message || 'Unknown error';
      setMessage('Failed to upload resume: ' + errorMsg);
    } finally {
      setIsUploading(false);
    }
  };

  const downloadResume = async () => {
    if (!candidate?.resumePath) {
      setMessage('No resume found');
      return;
    }

    try {
      const response = await api.get(`/profiles/candidate/${user.userId}/resume/download`, {
        responseType: 'blob'
      });

      // Create a URL to download the file
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const filename = candidate.resumePath.split('/').pop() || 'resume';

      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);

      setMessage('Resume downloaded successfully!');
    } catch (err) {
      setMessage('Failed to download resume');
    }
  };

  const getFileType = (path) => {
    if (!path) return 'Unknown';
    const ext = path.split('.').pop().toLowerCase();
    switch (ext) {
      case 'pdf': return 'PDF';
      case 'doc': return 'DOC';
      case 'docx': return 'DOCX';
      default: return 'Unknown';
    }
  };

  const profileForm = ({ label, name, type = 'text', placeholder, value, onChange }) => (
    <div className="mb-4">
      <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>
      <input
        name={name}
        type={type}
        value={value || ''}
        onChange={onChange}
        className="w-full border border-gray-200 rounded-xl px-3 py-2 focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200"
        placeholder={placeholder}
      />
    </div>
  );

  const textAreaForm = ({ label, name, value, onChange, placeholder, rows = 3 }) => (
    <div className="mb-4">
      <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>
      <textarea
        name={name}
        value={value || ''}
        onChange={onChange}
        className="w-full border border-gray-200 rounded-xl px-3 py-2 focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200"
        rows={rows}
        placeholder={placeholder}
      />
    </div>
  );

  // Show loading if user not set yet
  if (!user) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full animate-spin mx-auto mb-4" />
          <p className="text-gray-600">Checking authentication...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 pb-12">
      <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <div className="w-14 h-14 bg-gradient-to-r from-primary-600 to-primary-500 rounded-2xl flex items-center justify-center">
              <User className="w-7 h-7 text-white" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-gray-900">My Profile</h1>
              <p className="text-gray-500">
                {candidate ? 'Job Seeker Profile' : 'Employer Profile'}
              </p>
            </div>
          </div>
          <button
            onClick={() => setEdit(!edit)}
            className="px-4 py-2 border border-gray-200 rounded-xl hover:bg-gray-50 transition-all duration-200 flex items-center gap-2"
          >
            {edit ? <Edit className="w-4 h-4" /> : <Edit className="w-4 h-4" />}
            {edit ? 'View Profile' : 'Edit Profile'}
          </button>
        </div>

        {/* Message */}
        {message && (
          <div className="mb-6 p-4 bg-green-50 border border-green-200 rounded-xl flex items-center gap-3">
            <Save className="w-5 h-5 text-green-600" />
            <p className="text-sm text-green-700">{message}</p>
          </div>
        )}

        {/* Profile Card */}
        <div className="bg-white rounded-2xl shadow-lg border border-gray-100">
          <div className="p-6 md:p-8">
            {candidate ? (
              <>
                {!edit ? (
                  <>
                    <div className="space-y-4">
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Full Name</h3>
                        <p className="text-lg font-semibold text-gray-900">{candidate.fullName}</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Professional Title</h3>
                        <p className="text-lg text-gray-700">{candidate.title || 'Not specified'}</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Contact Information</h3>
                        <div className="flex flex-col sm:flex-row gap-2 text-gray-700">
                          <span className="flex items-center gap-2">
                            <Phone className="w-4 h-4" /> {candidate.phone || 'Not provided'}
                          </span>
                          <span className="hidden sm:inline">|</span>
                          <Mail className="w-4 h-4" /> {user.username}
                        </div>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Skills</h3>
                        <p className="text-gray-700">{candidate.skills || 'Not specified'}</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Experience</h3>
                        <p className="text-gray-700">{candidate.yearsExperience || 0} years</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Bio</h3>
                        <p className="text-gray-700 whitespace-pre-line">{candidate.bio || 'Not provided'}</p>
                      </div>

                      {/* Resume Section - View Mode */}
                      {candidate.resumePath && (
                        <div className="mt-6 p-4 bg-gray-50 rounded-xl border border-gray-200">
                          <h3 className="text-sm font-medium text-gray-500 mb-3 flex items-center gap-2">
                            <FileText className="w-4 h-4 text-primary-600" />
                            Resume
                          </h3>
                          <div className="flex items-center justify-between">
                            <div className="flex items-center gap-3">
                              <Check className="w-5 h-5 text-green-500" />
                              <div>
                                <p className="font-medium text-gray-900">{candidate.resumePath.split('/').pop() || 'Uploaded Resume'}</p>
                                <p className="text-sm text-gray-500">{getFileType(candidate.resumePath)} • Stored</p>
                              </div>
                            </div>
                            <div className="flex gap-2">
                              <button
                                onClick={downloadResume}
                                className="px-3 py-1.5 text-sm text-primary-600 bg-primary-50 border border-primary-200 rounded-lg hover:bg-primary-100 transition-colors flex items-center gap-1.5"
                              >
                                <Download className="w-4 h-4" />
                                Download
                              </button>
                              <button
                                onClick={() => {
                                  setEdit(true);
                                  // Trigger file input for resume upload
                                  if (fileInputRefEdit.current) {
                                    fileInputRefEdit.current.click();
                                  }
                                }}
                                className="px-3 py-1.5 text-sm text-primary-600 bg-primary-50 border border-primary-200 rounded-lg hover:bg-primary-100 transition-colors flex items-center gap-1.5"
                              >
                                <Upload className="w-4 h-4" />
                                Update Resume
                              </button>
                            </div>
                          </div>
                        </div>
                      )}

                      {/* Resume Section - No Resume Uploaded */}
                      {!candidate.resumePath && (
                        <div className="mt-6">
                          <h3 className="text-sm font-medium text-gray-500 mb-3 flex items-center gap-2">
                            <FileText className="w-4 h-4 text-gray-400" />
                            Resume
                          </h3>
                          <div className="border-2 border-dashed border-gray-200 rounded-xl p-4 text-center">
                            <Upload className="w-8 h-8 text-gray-400 mx-auto mb-2" />
                            <p className="text-gray-600 mb-3">No resume uploaded</p>

                            <input
                              type="file"
                              ref={fileInputRef}
                              accept=".pdf,.doc,.docx"
                              onChange={handleFileSelect}
                              className="mb-3"
                            />

                            {selectedFile && (
                              <button
                                onClick={handleUploadResume}
                                disabled={isUploading}
                                className="px-4 py-2 bg-gradient-to-r from-primary-600 to-primary-500 text-white rounded-xl hover:from-primary-700 hover:to-primary-600 transition-all duration-200 flex items-center gap-2 mx-auto"
                              >
                                {isUploading ? (
                                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                                ) : (
                                  <Upload className="w-4 h-4" />
                                )}
                                {isUploading ? 'Uploading...' : 'Upload Resume'}
                              </button>
                            )}
                          </div>
                        </div>
                      )}
                    </div>
                  </>
                ) : (
                  <div className="space-y-4">
                    {profileForm({
                      label: 'Full Name',
                      name: 'fullName',
                      value: form.fullName,
                      onChange: handleChange,
                      placeholder: 'John Doe'
                    })}
                    {profileForm({
                      label: 'Professional Title',
                      name: 'title',
                      value: form.title,
                      onChange: handleChange,
                      placeholder: 'Senior Software Engineer'
                    })}
                    {profileForm({
                      label: 'Phone',
                      name: 'phone',
                      value: form.phone,
                      onChange: handleChange,
                      placeholder: '+1 (555) 123-4567'
                    })}
                    {profileForm({
                      label: 'Skills (comma-separated)',
                      name: 'skills',
                      value: form.skills,
                      onChange: handleChange,
                      placeholder: 'JavaScript, React, Node.js, AWS'
                    })}
                    {profileForm({
                      label: 'Years of Experience',
                      name: 'yearsExperience',
                      type: 'number',
                      value: form.yearsExperience,
                      onChange: handleChange,
                      placeholder: '5'
                    })}
                    {textAreaForm({
                      label: 'Bio / Summary',
                      name: 'bio',
                      value: form.bio,
                      onChange: handleChange,
                      placeholder: 'Write a brief summary about yourself...'
                    })}

                    {/* Resume Upload Section - Edit Mode */}
                    <div className="mt-6 p-4 bg-gray-50 rounded-xl border border-gray-200">
                      <h3 className="text-sm font-medium text-gray-500 mb-3 flex items-center gap-2">
                        <FileText className="w-4 h-4 text-primary-600" />
                        Resume
                      </h3>

                      {candidate.resumePath ? (
                        <div className="space-y-3">
                          <div className="flex items-center justify-between">
                            <div className="flex items-center gap-2">
                              <Check className="w-4 h-4 text-green-500" />
                              <span className="text-sm text-gray-700">
                                Resume: <span className="font-medium">{candidate.resumePath.split('/').pop()}</span>
                              </span>
                            </div>
                            <div className="flex gap-2">
                              <button
                                onClick={downloadResume}
                                className="text-sm text-primary-600 bg-primary-50 border border-primary-200 rounded-lg px-3 py-1.5 hover:bg-primary-100 font-medium flex items-center gap-1.5"
                              >
                                <Download className="w-4 h-4" />
                                Download
                              </button>
                              <button
                                onClick={() => fileInputRefEdit.current?.click()}
                                className="text-sm text-primary-600 bg-primary-50 border border-primary-200 rounded-lg px-3 py-1.5 hover:bg-primary-100 font-medium flex items-center gap-1.5"
                              >
                                <Upload className="w-4 h-4" />
                                Update
                              </button>
                            </div>
                          </div>

                          <div className="border-dashed border-2 border-gray-200 rounded-lg p-3 text-center">
                            <p className="text-xs text-gray-500 mb-2">Click "Update" then select a new file</p>
                            <input
                              ref={fileInputRefEdit}
                              type="file"
                              accept=".pdf,.doc,.docx"
                              onChange={handleFileSelect}
                              className="text-xs"
                            />
                            {selectedFile && (
                              <button
                                onClick={handleUploadResume}
                                disabled={isUploading}
                                className="mt-2 px-3 py-1 text-xs bg-primary-600 text-white rounded hover:bg-primary-700 disabled:opacity-50 flex items-center gap-1 mx-auto"
                              >
                                {isUploading ? (
                                  <div className="w-3 h-3 border border-white border-t-transparent rounded-full animate-spin" />
                                ) : (
                                  <Upload className="w-3 h-3" />
                                )}
                                Replace
                              </button>
                            )}
                          </div>
                        </div>
                      ) : (
                        <div className="border-dashed border-2 border-gray-200 rounded-lg p-4 text-center">
                          <Upload className="w-6 h-6 text-gray-400 mx-auto mb-2" />
                          <p className="text-xs text-gray-600 mb-2">No resume uploaded</p>
                          <input
                            type="file"
                            accept=".pdf,.doc,.docx"
                            onChange={handleFileSelect}
                          />
                          {selectedFile && (
                            <button
                              onClick={handleUploadResume}
                              disabled={isUploading}
                              className="mt-2 px-4 py-1.5 text-sm bg-primary-600 text-white rounded hover:bg-primary-700 disabled:opacity-50 flex items-center gap-1.5 mx-auto"
                            >
                              {isUploading ? (
                                <div className="w-3 h-3 border-2 border-white border-t-transparent rounded-full animate-spin" />
                              ) : (
                                <Upload className="w-3 h-3" />
                              )}
                              Upload Resume
                            </button>
                          )}
                        </div>
                      )}
                    </div>
                  </div>
                )}
              </>
            ) : (
              <>
                {!edit ? (
                  <>
                    <div className="space-y-4">
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Company Name</h3>
                        <p className="text-lg font-semibold text-gray-900">{employer?.companyName || 'Not set'}</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Industry</h3>
                        <p className="text-lg text-gray-700">{employer?.industry || 'Not specified'}</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Location</h3>
                        <p className="text-gray-700 flex items-center gap-2">
                          <MapPin className="w-4 h-4" /> {employer?.location || 'Not specified'}
                        </p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Website</h3>
                        <p className="text-gray-700">{employer?.website || 'Not specified'}</p>
                      </div>
                      <div>
                        <h3 className="text-sm font-medium text-gray-500 mb-1">Company Description</h3>
                        <p className="text-gray-700 whitespace-pre-line">{employer?.description || 'No description available'}</p>
                      </div>
                    </div>
                  </>
                ) : (
                  <div className="space-y-4">
                    {profileForm({
                      label: 'Company Name',
                      name: 'companyName',
                      value: form.companyName,
                      onChange: handleChange,
                      placeholder: 'TechCorp Inc.'
                    })}
                    {profileForm({
                      label: 'Website',
                      name: 'website',
                      value: form.website,
                      onChange: handleChange,
                      placeholder: 'https://example.com'
                    })}
                    {profileForm({
                      label: 'Industry',
                      name: 'industry',
                      value: form.industry,
                      onChange: handleChange,
                      placeholder: 'Software Development'
                    })}
                    {profileForm({
                      label: 'Location',
                      name: 'location',
                      value: form.location,
                      onChange: handleChange,
                      placeholder: 'New York, NY'
                    })}
                    {textAreaForm({
                      label: 'Company Description',
                      name: 'description',
                      value: form.description,
                      onChange: handleChange,
                      placeholder: 'Tell us about your company...'
                    })}
                  </div>
                )}
              </>
            )}

            {/* Action Buttons */}
            {edit && (
              <div className="flex justify-end gap-3 mt-6 pt-4 border-t border-gray-100">
                <button
                  onClick={() => setEdit(false)}
                  className="px-4 py-2 border border-gray-200 rounded-xl hover:bg-gray-50 transition-all duration-200"
                >
                  Cancel
                </button>
                <button
                  onClick={handleSave}
                  disabled={saving}
                  className="px-4 py-2 bg-gradient-to-r from-primary-600 to-primary-500 text-white rounded-xl hover:from-primary-700 hover:to-primary-600 transition-all duration-200 flex items-center gap-2"
                >
                  {saving ? (
                    <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  ) : (
                    <Save className="w-4 h-4" />
                  )}
                  {saving ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}