import React from 'react';

export default function AuthLayout({ children, className = '' }) {
  return (
    <div className={`min-h-screen bg-gradient-to-br from-gray-50 via-white to-primary-50 flex flex-col justify-center items-center px-4 py-12 sm:px-6 lg:px-8 relative overflow-hidden ${className}`}>
      {/* Decorative background elements */}
      <div className="absolute top-0 left-0 w-72 h-72 bg-primary-100 rounded-full filter blur-3xl opacity-40 -translate-x-1/3 -translate-y-1/3 animate-pulse" />
      <div className="absolute bottom-0 right-0 w-96 h-96 bg-primary-50 rounded-full filter blur-3xl opacity-40 translate-x-1/3 translate-y-1/3 animate-pulse delay-1000" />
      <div className="absolute top-1/2 left-1/2 w-64 h-64 bg-secondary-100 rounded-full filter blur-3xl opacity-20 -translate-x-1/2 -translate-y-1/2 animate-pulse delay-500" />

      {/* Floating geometric shapes */}
      <div className="absolute top-20 right-20 w-16 h-16 border-2 border-primary-200 rounded-xl rotate-12 animate-bounce-slow opacity-50" />
      <div className="absolute bottom-40 left-10 w-12 h-12 bg-secondary-200 rounded-lg rotate-6 animate-pulse-slow opacity-50" />
      <div className="absolute top-40 right-40 w-8 h-8 bg-primary-200 rounded-full animate-bounce-slower opacity-30" />

      <div className="sm:w-full sm:max-w-md z-10 relative w-full">
        {children}
      </div>
    </div>
  );
}