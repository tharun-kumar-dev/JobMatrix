import React from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Globe, Users, Star, Heart } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="bg-gray-900 text-white mt-auto">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 lg:py-16">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8 lg:gap-12">
          {/* Brand */}
          <div className="space-y-6">
            <Link to="/" className="flex items-center space-x-2">
              <div className="w-12 h-12 bg-gradient-to-r from-primary-500 to-primary-600 rounded-xl flex items-center justify-center">
                <Briefcase className="w-7 h-7 text-white" />
              </div>
              <span className="text-2xl font-bold text-white">JobMatrix</span>
            </Link>
            <p className="text-gray-400 text-sm leading-relaxed">
              Connecting talented professionals with the best job opportunities worldwide.
              Find your dream career or hire top talent today.
            </p>
          </div>

          {/* For Job Seekers */}
          <div className="space-y-6">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 bg-primary-500/20 rounded-lg flex items-center justify-center">
                <Users className="w-4 h-4 text-primary-400" />
              </div>
              <h3 className="text-sm font-semibold text-white uppercase tracking-wide">For Job Seekers</h3>
            </div>
            <ul className="space-y-3">
              <li>
                <Link to="/" className="text-sm text-gray-400 hover:text-primary-400 transition-colors flex items-center gap-2 group">
                  <Globe className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity" />
                  Browse Jobs
                </Link>
              </li>
              <li>
                <Link to="/profile" className="text-sm text-gray-400 hover:text-primary-400 transition-colors flex items-center gap-2 group">
                  <Star className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity" />
                  Build Profile
                </Link>
              </li>
              <li>
                <Link to="/applications" className="text-sm text-gray-400 hover:text-primary-400 transition-colors flex items-center gap-2 group">
                  <Briefcase className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity" />
                  Track Applications
                </Link>
              </li>
            </ul>
          </div>

          {/* For Employers & Company */}
          <div className="space-y-6">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 bg-secondary-500/20 rounded-lg flex items-center justify-center">
                <Briefcase className="w-4 h-4 text-secondary-400" />
              </div>
              <h3 className="text-sm font-semibold text-white uppercase tracking-wide">For Employers</h3>
            </div>
            <ul className="space-y-3">
              <li>
                <Link to="/post-job" className="text-sm text-gray-400 hover:text-secondary-400 transition-colors flex items-center gap-2 group">
                  <Briefcase className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity" />
                  Post a Job
                </Link>
              </li>
              <li>
                <Link to="/employer-dashboard" className="text-sm text-gray-400 hover:text-secondary-400 transition-colors flex items-center gap-2 group">
                  <Briefcase className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity" />
                  Manage Jobs
                </Link>
              </li>
            </ul>

            <div className="flex items-center gap-2 pt-4 border-t border-gray-800">
              <div className="w-8 h-8 bg-purple-500/20 rounded-lg flex items-center justify-center">
                <Star className="w-4 h-4 text-purple-400" />
              </div>
              <h3 className="text-sm font-semibold text-white uppercase tracking-wide">Company</h3>
            </div>
            <ul className="space-y-3">
              <li>
                <Link to="/about" className="text-sm text-gray-400 hover:text-purple-400 transition-colors">About Us</Link>
              </li>
            </ul>
          </div>
        </div>

        <div className="border-t border-gray-800 mt-12 pt-8">
          <div className="flex flex-col md:flex-row md:items-end md:justify-between gap-4">
            <p className="text-sm text-gray-500 flex items-center gap-1.5">
              Made with <Heart className="w-4 h-4 text-red-500 fill-current" /> by JobMatrix Team
            </p>
            <p className="text-sm text-gray-500 md:ml-auto">
              &copy; {new Date().getFullYear()} JobMatrix. All rights reserved.
            </p>
          </div>
        </div>
      </div>
    </footer>
  );
}