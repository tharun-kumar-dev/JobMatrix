import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { User, Mail, Lock, UserPlus, AlertCircle, Briefcase, Users, Eye, EyeOff, CheckCircle2 } from 'lucide-react';
import api from '../api/axios';
import AuthLayout from '../components/AuthLayout';

export default function Register() {
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('ROLE_CANDIDATE');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [passwordStrength, setPasswordStrength] = useState(0);
  const navigate = useNavigate();

  const calculatePasswordStrength = (pwd) => {
    let strength = 0;
    if (pwd.length >= 8) strength += 25;
    if (/[A-Z]/.test(pwd)) strength += 25;
    if (/[0-9]/.test(pwd)) strength += 25;
    if (/[^A-Za-z0-9]/.test(pwd)) strength += 25;
    return strength;
  };

  const handlePasswordChange = (e) => {
    const pwd = e.target.value;
    setPassword(pwd);
    setPasswordStrength(calculatePasswordStrength(pwd));
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    if (passwordStrength < 50) {
      setError('Please use a stronger password (min 8 chars, uppercase, number, special char)');
      return;
    }
    setIsLoading(true);
    setError('');
    try {
      const response = await api.post('/auth/register', { username, email, password, role });
      // Auto-login after successful registration
      const loginResponse = await api.post('/auth/login', { username, password });
      const user = {
        ...loginResponse.data,
        token: loginResponse.data.token,
        userId: loginResponse.data.userId || loginResponse.data.user?.id,
        username: loginResponse.data.username || loginResponse.data.user?.username,
        email: loginResponse.data.email || loginResponse.data.user?.email,
        roles: loginResponse.data.roles || loginResponse.data.user?.roles || []
      };
      localStorage.setItem('user', JSON.stringify(user));
      navigate('/');
    } catch (err) {
      // Handle different error response formats
      if (err.response?.data) {
        if (typeof err.response.data === 'string') {
          // Handle string error messages
          if (err.response.data.includes('already taken') || err.response.data.includes('already in use')) {
            setError(err.response.data);
          } else if (err.response.status === 500) {
            setError('Server error. Please check if the backend is running.');
          } else if (err.response.status === 403) {
            setError('Unable to register. Please contact support if the problem persists.');
          } else {
            setError(err.response.data);
          }
        } else if (err.response.data.message) {
          setError(err.response.data.message);
        } else if (err.response.data.error) {
          setError(err.response.data.error);
        } else if (typeof err.response.data === 'object') {
          // Handle validation error map from @Valid (e.g., {"role": "Role is required"})
          const fieldErrors = Object.values(err.response.data);
          if (fieldErrors.length > 0) {
            setError(fieldErrors[0]);
          } else {
            setError('Registration failed. Please try again.');
          }
        } else {
          setError('Registration failed. Please try again.');
        }
      } else if (!err.response) {
        // Network error - backend unreachable
        setError('Cannot connect to server. Please ensure the backend is running on port 8083.');
      } else {
        setError('Registration failed: ' + (err.message || 'Unknown error'));
      }
    } finally {
      setIsLoading(false);
    }
  };

  const roleOptions = [
    { value: 'ROLE_CANDIDATE', label: 'Candidate (Job Seeker)', icon: User, color: 'bg-primary-100 text-primary-600' },
    { value: 'ROLE_EMPLOYER', label: 'Employer (Recruiter)', icon: Briefcase, color: 'bg-secondary-100 text-secondary-600' },
  ];

  return (
    <AuthLayout>
      <div className="sm:w-full sm:max-w-md z-10 relative">
        {/* Header */}
        <div className="text-center mb-10">
          <div className="mx-auto w-18 h-18 bg-gradient-to-r from-primary-600 via-primary-500 to-primary-400 rounded-3xl flex items-center justify-center mb-5 shadow-xl shadow-primary-500/25">
            <UserPlus className="w-9 h-9 text-white" />
          </div>
          <h1 className="text-4xl font-bold text-gray-900 mb-2 bg-gradient-to-r from-gray-900 to-primary-600 bg-clip-text text-transparent">
            Create Account
          </h1>
          <p className="text-gray-600 text-lg">Join JobMatrix and start your career journey</p>
        </div>

        {/* Error Alert */}
        {error && (
          <div className="mb-6 p-4 bg-red-50 border border-red-200 rounded-xl flex items-center gap-3 animate-slide-down">
            <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0" />
            <p className="text-sm text-red-700">{error}</p>
          </div>
        )}

        {/* Register Form */}
        <form onSubmit={handleRegister} className="space-y-6 bg-white/80 backdrop-blur-sm px-8 py-8 rounded-3xl shadow-2xl border border-gray-100">
          <div className="space-y-5">
            {/* Username Field */}
            <div>
              <label htmlFor="username" className="block text-sm font-medium text-gray-700 mb-2 flex items-center gap-1">
                <User className="w-4 h-4" />
                Username
              </label>
              <div className="relative">
                <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
                  <User className="w-5 h-5" />
                </div>
                <input
                  id="username"
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full pl-10 pr-4 py-3.5 border border-gray-200 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200 bg-white hover:border-gray-300 placeholder-gray-400"
                  placeholder="Enter your username"
                  required
                  autoComplete="username"
                  minLength={3}
                />
              </div>
            </div>

            {/* Email Field */}
            <div>
              <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-2 flex items-center gap-1">
                <Mail className="w-4 h-4" />
                Email
              </label>
              <div className="relative">
                <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
                  <Mail className="w-5 h-5" />
                </div>
                <input
                  id="email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full pl-10 pr-4 py-3.5 border border-gray-200 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200 bg-white hover:border-gray-300 placeholder-gray-400"
                  placeholder="Enter your email"
                  required
                  autoComplete="email"
                />
              </div>
            </div>

            {/* Password Field */}
            <div>
              <label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-2 flex items-center gap-1">
                <Lock className="w-4 h-4" />
                Password
              </label>
              <div className="relative">
                <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
                  <Lock className="w-5 h-5" />
                </div>
                <input
                  id="password"
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={handlePasswordChange}
                  className="w-full pl-10 pr-12 py-3.5 border border-gray-200 rounded-xl focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-all duration-200 bg-white hover:border-gray-300 placeholder-gray-400"
                  placeholder="Create a password"
                  required
                  autoComplete="new-password"
                  minLength={8}
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                >
                  {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
                </button>
              </div>

              {/* Password Strength Indicator */}
              {password.length > 0 && (
                <div className="mt-2">
                  <div className="flex gap-1 h-1.5">
                    {[1, 2, 3, 4].map((level) => (
                      <div
                        key={level}
                        className={`flex-1 rounded transition-colors ${
                          passwordStrength >= level * 25
                            ? level <= 2
                              ? 'bg-red-500'
                              : level === 3
                              ? 'bg-yellow-500'
                              : 'bg-green-500'
                            : 'bg-gray-200'
                        }`}
                      />
                    ))}
                  </div>
                  <p className="text-xs text-gray-500 mt-1">
                    {passwordStrength < 25 ? 'Very weak' : passwordStrength < 50 ? 'Weak' : passwordStrength < 75 ? 'Good' : 'Strong'}
                  </p>
                </div>
              )}
            </div>

            {/* Role Selection */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-3 flex items-center gap-1">
                <Users className="w-4 h-4" />
                Register as
              </label>
              <div className="grid grid-cols-2 gap-3">
                {roleOptions.map((option) => {
                  const Icon = option.icon;
                  const isSelected = role === option.value;
                  return (
                    <button
                      key={option.value}
                      type="button"
                      onClick={() => setRole(option.value)}
                      className={`relative p-4 rounded-xl border-2 transition-all duration-200 flex flex-col items-center gap-2 ${
                        isSelected
                          ? 'border-primary-500 bg-primary-50 shadow-lg shadow-primary-500/10'
                          : 'border-gray-200 bg-white hover:border-gray-300 hover:bg-gray-50'
                      }`}
                    >
                      <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${option.color}`}>
                        <Icon className="w-5 h-5" />
                      </div>
                      <span className="text-sm font-medium text-gray-700 text-center">{option.label}</span>
                      {isSelected && (
                        <CheckCircle2 className="w-5 h-5 text-primary-500 absolute top-2 right-2" />
                      )}
                    </button>
                  );
                })}
              </div>
            </div>
          </div>

          {/* Submit Button */}
          <button
            type="submit"
            disabled={isLoading}
            className="w-full py-3.5 px-4 bg-gradient-to-r from-primary-600 via-primary-500 to-primary-600 text-white font-semibold rounded-xl hover:from-primary-700 hover:via-primary-600 hover:to-primary-700 focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed shadow-lg shadow-primary-500/25 hover:shadow-xl hover:shadow-primary-500/30 transform hover:-translate-y-0.5 active:translate-y-0"
          >
            {isLoading ? (
              <span className="flex items-center justify-center gap-2">
                <svg className="animate-spin h-5 w-5" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
                  <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                </svg>
                Creating Account...
              </span>
            ) : (
              'Create Account'
            )}
          </button>

          {/* Login Link */}
          <div className="text-center text-sm text-gray-600">
            Already have an account?{' '}
            <Link to="/login" className="font-medium text-primary-600 hover:text-primary-700 transition-colors hover:underline">
              Sign in
            </Link>
          </div>
        </form>
      </div>
    </AuthLayout>
  );
}