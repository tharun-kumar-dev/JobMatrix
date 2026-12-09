import React from 'react';
import Navbar from './Navbar';
import Footer from './Footer';

export default function Layout({ children, className = '' }) {
  return (
    <div className={`flex flex-col min-h-screen bg-gray-50 ${className}`}>
      <Navbar />
      <main className="flex-grow pt-16 md:pt-20">
        {children}
      </main>
      <Footer />
    </div>
  );
}