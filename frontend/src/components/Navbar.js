import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Menu, X, Briefcase, Home, FileText, User, Users, LogOut, LogIn, UserPlus, ChevronDown, Shield } from 'lucide-react';

export default function Navbar() {
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = React.useState(false);
  const [userMenuOpen, setUserMenuOpen] = React.useState(false);
  const user = JSON.parse(localStorage.getItem('user'));

  const handleLogout = () => {
    localStorage.removeItem('user');
    setUserMenuOpen(false);
    navigate('/login');
  };

  const navigationLinks = [
    { name: 'Find Jobs', href: '/', icon: Home },
    { name: 'About', href: '/about', icon: Users },
    { name: 'Post Job', href: '/post-job', icon: Briefcase, roles: ['ROLE_EMPLOYER'] },
    { name: 'Manage Jobs', href: '/employer-dashboard', icon: Briefcase, roles: ['ROLE_EMPLOYER'] },
    { name: 'My Applications', href: '/applications', icon: FileText, roles: ['ROLE_CANDIDATE'] },
    { name: 'Profile', href: '/profile', icon: User, roles: ['ROLE_CANDIDATE', 'ROLE_EMPLOYER'] },
    { name: 'Admin Dashboard', href: '/dashboard', icon: Shield, roles: ['ROLE_ADMIN'] },
  ];

  const getInitials = (name) => {
    return name
      .split(' ')
      .map((n) => n[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  };

  const getRoleBadge = (roles) => {
    if (!roles) return null;
    if (roles.includes('ROLE_ADMIN')) return { label: 'Admin', color: 'bg-purple-100 text-purple-700' };
    if (roles.includes('ROLE_EMPLOYER')) return { label: 'Employer', color: 'bg-secondary-100 text-secondary-700' };
    if (roles.includes('ROLE_CANDIDATE')) return { label: 'Candidate', color: 'bg-primary-100 text-primary-700' };
    return { label: 'User', color: 'bg-gray-100 text-gray-700' };
  };

  return (
    <>
      {/* Desktop Header */}
      <header className="bg-white/95 backdrop-blur-sm fixed w-full z-50 border-b border-gray-200 shadow-sm shadow-gray-100">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            {/* Logo */}
            <Link to="/" className="flex items-center space-x-2">
              <div className="w-10 h-10 bg-gradient-to-r from-primary-600 to-primary-500 rounded-xl flex items-center justify-center shadow-lg shadow-primary-500/25">
                <Briefcase className="w-6 h-6 text-white" />
              </div>
              <span className="text-2xl font-bold bg-gradient-to-r from-primary-600 to-primary-800 bg-clip-text text-transparent">
                JobMatrix
              </span>
            </Link>

            {/* Desktop Navigation */}
            <nav className="hidden md:flex items-center space-x-1">
              {navigationLinks.map((link) => {
                const Icon = link.icon;
                if (link.roles && user?.roles) {
                  if (!link.roles.some((role) => user.roles.includes(role))) {
                    return null;
                  }
                }
                return (
                  <Link
                    key={link.name}
                    to={link.href}
                    className="flex items-center space-x-2 px-4 py-2.5 text-gray-600 hover:text-primary-600 rounded-lg transition-all duration-200 hover:bg-gray-100 font-medium text-sm"
                  >
                    <Icon className="w-4 h-4" />
                    <span>{link.name}</span>
                  </Link>
                );
              })}
            </nav>

            {/* User Actions */}
            <div className="flex items-center space-x-3">
              {user ? (
                <>
                  {/* User Dropdown */}
                  <div className="relative">
                    <button
                      onClick={() => setUserMenuOpen(!userMenuOpen)}
                      className="flex items-center space-x-2 px-3 py-2 rounded-lg hover:bg-gray-100 transition-all duration-200"
                      aria-label="User menu"
                    >
                      <div className="w-8 h-8 bg-gradient-to-r from-primary-500 to-primary-600 rounded-full flex items-center justify-center text-white font-medium text-sm">
                        {getInitials(user.username || 'User')}
                      </div>
                      <span className="hidden md:block font-medium text-gray-700 text-sm">{user.username}</span>
                      <ChevronDown className="w-4 h-4 text-gray-500 hidden md:block" />
                    </button>

                    {userMenuOpen && (
                      <div className="absolute right-0 mt-2 w-56 bg-white rounded-xl shadow-xl border border-gray-100 py-2 animate-slide-down z-50">
                        <div className="px-4 py-3 border-b border-gray-100">
                          <p className="font-medium text-gray-900 text-sm">{user.username}</p>
                          <p className="text-xs text-gray-500">{user.email}</p>
                          {user.roles && (
                            <div className="flex gap-1 mt-2">
                              {user.roles.map((role) => {
                                const badge = getRoleBadge([role]);
                                return (
                                  <span
                                    key={role}
                                    className={`px-2 py-0.5 text-xs font-medium rounded-full ${badge.color}`}
                                  >
                                    {badge.label}
                                  </span>
                                );
                              })}
                            </div>
                          )}
                        </div>
                        <Link
                          to="/profile"
                          className="flex items-center space-x-3 px-4 py-2.5 text-gray-700 hover:bg-gray-50 transition-colors"
                          onClick={() => setUserMenuOpen(false)}
                        >
                          <User className="w-5 h-5 text-gray-400" />
                          <span className="font-medium">My Profile</span>
                        </Link>
                        {user.roles?.includes('ROLE_CANDIDATE') && (
                          <Link
                            to="/applications"
                            className="flex items-center space-x-3 px-4 py-2.5 text-gray-700 hover:bg-gray-50 transition-colors"
                            onClick={() => setUserMenuOpen(false)}
                          >
                            <FileText className="w-5 h-5 text-gray-400" />
                            <span className="font-medium">My Applications</span>
                          </Link>
                        )}
                        {user.roles?.includes('ROLE_EMPLOYER') && (
                          <Link
                            to="/post-job"
                            className="flex items-center space-x-3 px-4 py-2.5 text-gray-700 hover:bg-gray-50 transition-colors"
                            onClick={() => setUserMenuOpen(false)}
                          >
                            <Briefcase className="w-5 h-5 text-gray-400" />
                            <span className="font-medium">Post a Job</span>
                          </Link>
                        )}
                        {user.roles?.includes('ROLE_EMPLOYER') && (
                          <Link
                            to="/employer-dashboard"
                            className="flex items-center space-x-3 px-4 py-2.5 text-gray-700 hover:bg-gray-50 transition-colors"
                            onClick={() => setUserMenuOpen(false)}
                          >
                            <Briefcase className="w-5 h-5 text-gray-400" />
                            <span className="font-medium">Manage Jobs</span>
                          </Link>
                        )}
                        {user.roles?.includes('ROLE_ADMIN') && (
                          <Link
                            to="/dashboard"
                            className="flex items-center space-x-3 px-4 py-2.5 text-gray-700 hover:bg-gray-50 transition-colors"
                            onClick={() => setUserMenuOpen(false)}
                          >
                            <Shield className="w-5 h-5 text-gray-400" />
                            <span className="font-medium">Admin Dashboard</span>
                          </Link>
                        )}
                        <div className="border-t border-gray-100 my-2" />
                        <button
                          onClick={handleLogout}
                          className="flex w-full items-center space-x-3 px-4 py-2.5 text-red-600 hover:bg-red-50 transition-colors"
                        >
                          <LogOut className="w-5 h-5" />
                          <span className="font-medium">Logout</span>
                        </button>
                      </div>
                    )}
                  </div>
                </>
              ) : (
                <>
                  <Link
                    to="/login"
                    className="flex items-center space-x-2 px-4 py-2 text-gray-600 hover:text-primary-600 rounded-lg transition-all duration-200 hover:bg-gray-100 font-medium text-sm"
                  >
                    <LogIn className="w-4 h-4" />
                    <span>Login</span>
                  </Link>
                  <Link
                    to="/register"
                    className="flex items-center space-x-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-all duration-200 font-medium text-sm shadow-lg shadow-primary-500/25"
                  >
                    <UserPlus className="w-4 h-4" />
                    <span>Register</span>
                  </Link>
                </>
              )}

              {/* Mobile Menu Button */}
              <button
                className="md:hidden p-2 rounded-lg text-gray-600 hover:bg-gray-100"
                onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              >
                {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* Mobile Menu */}
      {mobileMenuOpen && (
        <div className="md:hidden bg-white border-t border-gray-200 shadow-lg animate-slide-down">
          <div className="px-4 pt-2 pb-4 space-y-1">
            {navigationLinks.map((link) => {
              const Icon = link.icon;
              if (link.roles && user?.roles) {
                if (!link.roles.some((role) => user.roles.includes(role))) {
                  return null;
                }
              }
              return (
                <Link
                  key={link.name}
                  to={link.href}
                  className="flex items-center space-x-3 px-4 py-3 text-gray-600 hover:text-primary-600 rounded-lg transition-all duration-200 hover:bg-gray-100"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  <Icon className="w-5 h-5" />
                  <span className="text-base font-medium">{link.name}</span>
                </Link>
              );
            })}
            {user ? (
              <button
                onClick={() => {
                  setMobileMenuOpen(false);
                  handleLogout();
                }}
                className="flex w-full items-center space-x-3 px-4 py-3 text-gray-600 hover:text-red-600 rounded-lg transition-all duration-200 hover:bg-red-50"
              >
                <LogOut className="w-5 h-5" />
                <span className="text-base font-medium">Logout</span>
              </button>
            ) : (
              <>
                <Link
                  to="/login"
                  className="flex w-full items-center space-x-3 px-4 py-3 text-gray-600 hover:text-primary-600 rounded-lg transition-all duration-200 hover:bg-gray-100"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  <LogIn className="w-5 h-5" />
                  <span className="text-base font-medium">Login</span>
                </Link>
                <Link
                  to="/register"
                  className="flex w-full items-center space-x-3 justify-center px-4 py-3 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-all duration-200"
                  onClick={() => setMobileMenuOpen(false)}
                >
                  <UserPlus className="w-5 h-5" />
                  <span className="text-base font-medium">Register</span>
                </Link>
              </>
            )}
          </div>
        </div>
      )}

      {/* Close dropdown when clicking outside */}
      <div
        className={userMenuOpen ? 'fixed inset-0 z-40 md:hidden' : 'hidden'}
        onClick={() => setUserMenuOpen(false)}
        aria-hidden="true"
      />
    </>
  );
}