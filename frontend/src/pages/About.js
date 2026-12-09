import React from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Target, Rocket, Shield, Users, Award, Globe, Clock, TrendingUp, Check, Heart } from 'lucide-react';

export default function About() {
  const team = [
    {
      name: 'Sarah Chen',
      role: 'Founder & CEO',
      image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300&h=300&fit=crop&crop=face',
      bio: 'Visionary leader with 15+ years in recruitment technology, passionate about connecting talent with opportunity.'
    },
    {
      name: 'Michael Rodriguez',
      role: 'CTO',
      image: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=300&h=300&fit=crop&crop=face',
      bio: 'Tech entrepreneur building the future of job matching with AI-powered solutions.'
    },
    {
      name: 'Priya Sharma',
      role: 'Head of Product',
      image: 'https://images.unsplash.com/photo-1517841905240-472988babdf9?w=300&h=300&fit=crop&crop=face',
      bio: 'User-centric product leader focused on creating seamless job application experiences.'
    },
    {
      name: 'David Kim',
      role: 'Head of Engineering',
      image: 'https://images.unsplash.com/photo-1519085360753-af0119f82bc3?w=300&h=300&fit=crop&crop=face',
      bio: 'Full-stack developer building scalable infrastructure for millions of job seekers.'
    }
  ];

  const stats = [
    { value: '500K+', label: 'Active Users', icon: Users },
    { value: '2M+', label: 'Jobs Posted', icon: Briefcase },
    { value: '98%', label: 'Job Match Rate', icon: Target },
    { value: '24/7', label: 'Support Available', icon: Clock },
    { value: '15+', label: 'Countries Covered', icon: Globe },
    { value: '4.9★', label: 'User Rating', icon: Award }
  ];

  const features = [
    {
      icon: Rocket,
      title: 'Smart Matching',
      description: 'AI-powered algorithms match you with jobs that fit your skills and preferences'
    },
    {
      icon: Shield,
      title: 'Verified Employers',
      description: 'We verify all employers to ensure legitimate opportunities for candidates'
    },
    {
      icon: TrendingUp,
      title: 'Salary Insights',
      description: 'Market-competitive salary data helps you make informed career decisions'
    },
    {
      icon: Clock,
      title: 'Real-time Updates',
      description: 'Get instant notifications about job applications and status changes'
    }
  ];

  const coreValues = [
    {
      icon: Heart,
      title: 'Candidate First',
      description: 'We prioritize the needs and success of job seekers above all else'
    },
    {
      icon: Target,
      title: 'Precision Matching',
      description: 'Accurate, data-driven recommendations that actually work'
    },
    {
      icon: Check,
      title: 'Transparency',
      description: 'Clear, honest communication about every stage of the process'
    },
    {
      icon: Globe,
      title: 'Global Access',
      description: 'Connecting opportunities across borders and industries'
    }
  ];

  return (
    <div className="min-h-screen bg-gradient-to-b from-gray-50 to-white">

      {/* Hero Section */}
      <section className="relative overflow-hidden bg-gradient-to-r from-primary-600 to-primary-700 text-white pt-20 md:pt-24">
        <div className="absolute inset-0">
          <div className="absolute top-0 left-0 w-72 h-72 bg-white/10 rounded-full filter blur-3xl" />
          <div className="absolute bottom-0 right-0 w-96 h-96 bg-white/5 rounded-full filter blur-3xl" />
          <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[500px] h-[500px] bg-white/5 rounded-full filter blur-3xl" />
        </div>

        <div className="relative max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-16 md:py-24">
          <div className="text-center">
            <div className="inline-flex items-center gap-2 px-4 py-2 bg-white/10 rounded-full mb-6">
              <div className="w-2 h-2 bg-white/80 rounded-full animate-pulse" />
              <span className="text-sm font-medium">Founded in 2026</span>
            </div>

            <h1 className="text-4xl md:text-5xl lg:text-6xl font-bold mb-6">
              Empowering Careers Through Innovation
            </h1>

            <p className="text-xl text-white/90 mb-8 max-w-3xl mx-auto">
              JobMatrix is more than just a job platform – we're building the bridge between exceptional talent and transformative opportunities
            </p>

            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Link
                to="/"
                className="inline-flex items-center gap-2 px-6 py-3 bg-white text-primary-600 font-semibold rounded-xl hover:bg-gray-100 transition-all duration-200 shadow-lg shadow-black/10"
              >
                Browse Jobs
              </Link>
              <Link
                to="/register"
                className="inline-flex items-center gap-2 px-6 py-3 bg-transparent border-2 border-white text-white font-semibold rounded-xl hover:bg-white hover:text-primary-600 transition-all duration-200"
              >
                Join Now
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Stats Section */}
      <section className="py-16 bg-white">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-bold text-gray-900 mb-4">Trusted by Thousands</h2>
            <p className="text-gray-600 max-w-2xl mx-auto">Join the community where careers are transformed every day</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {stats.map((stat) => {
              const Icon = stat.icon;
              return (
                <div
                  key={stat.label}
                  className="group bg-gray-50 rounded-2xl p-6 text-center hover:bg-white transition-all duration-300 border border-gray-100"
                >
                  <div className="w-16 h-16 bg-primary-100 rounded-full flex items-center justify-center mx-auto mb-4 group-hover:scale-110 transition-transform duration-200">
                    <Icon className="w-8 h-8 text-primary-600" />
                  </div>
                  <div className="text-3xl font-bold text-gray-900 mb-2">{stat.value}</div>
                  <div className="text-gray-500 font-medium">{stat.label}</div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Mission & Vision */}
      <section className="py-20 bg-gradient-to-b from-gray-50 to-white">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-12 items-center">
            {/* Mission */}
            <div className="order-2 lg:order-1">
              <div className="inline-flex items-center gap-2 px-3 py-1 bg-primary-100 text-primary-700 rounded-full mb-6">
                <Target className="w-4 h-4" />
                <span className="text-sm font-medium">Our Mission</span>
              </div>

              <h2 className="text-3xl font-bold text-gray-900 mb-4">
                Connecting Talent with Opportunity
              </h2>

              <p className="text-gray-600 mb-6">
                We believe that great careers are built through meaningful connections. JobMatrix uses intelligent technology to match the right people with the right opportunities, making the job search process faster, fairer, and more successful for everyone.
              </p>

              <p className="text-gray-600 mb-6">
                Whether you're a career-seeker discovering your next opportunity or an employer finding exceptional talent, we provide the tools and insights you need to succeed in today's competitive job market.
              </p>

              <div className="flex gap-4">
                <Link
                  to="/"
                  className="inline-flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-xl hover:bg-primary-700 transition-all duration-200"
                >
                  Browse Jobs
                </Link>
                <Link
                  to="/register"
                  className="inline-flex items-center gap-2 px-4 py-2 border border-gray-200 text-gray-700 rounded-xl hover:bg-gray-50 transition-all duration-200"
                >
                  Sign Up Free
                </Link>
              </div>
            </div>

            {/* Vision */}
            <div className="order-1 lg:order-2">
              <div className="relative">
                <div className="absolute -top-6 -left-6 w-48 h-48 bg-primary-100 dark:bg-primary-900/20 rounded-full filter blur-3xl" />
                <div className="relative bg-white rounded-2xl shadow-xl border border-gray-100 p-8">
                  <div className="inline-flex items-center gap-2 px-3 py-1 bg-indigo-100 text-indigo-700 rounded-full mb-6">
                    <Rocket className="w-4 h-4" />
                    <span className="text-sm font-medium">Our Vision</span>
                  </div>

                  <h3 className="text-2xl font-bold text-gray-900 mb-4">
                    A World Where Every Career Thrives
                  </h3>

                  <p className="text-gray-600 mb-6">
                    By 2030, we envision a future where job seekers worldwide have instant access to opportunities that align with their passions and ambitions, and employers can easily discover the global talent pool.
                  </p>

                  <div className="space-y-3">
                    <div className="flex items-start gap-3">
                      <Check className="w-5 h-5 text-green-500 mt-0.5 flex-shrink-0" />
                      <span className="text-gray-600">AI-powered career recommendations</span>
                    </div>
                    <div className="flex items-start gap-3">
                      <Check className="w-5 h-5 text-green-500 mt-0.5 flex-shrink-0" />
                      <span className="text-gray-600">Universal job market access</span>
                    </div>
                    <div className="flex items-start gap-3">
                      <Check className="w-5 h-5 text-green-500 mt-0.5 flex-shrink-0" />
                      <span className="text-gray-600">Skills-based hiring future</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="py-20 bg-white">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-bold text-gray-900 mb-4">Why JobMatrix?</h2>
            <p className="text-gray-600 max-w-2xl mx-auto">Powerful features designed to make your job search or hiring journey effortless</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {features.map((feature) => {
              const Icon = feature.icon;
              return (
                <div
                  key={feature.title}
                  className="bg-gray-50 rounded-2xl p-6 hover:bg-white transition-all duration-300 border border-gray-100"
                >
                  <div className="w-12 h-12 bg-primary-100 rounded-xl flex items-center justify-center mb-4">
                    <Icon className="w-6 h-6 text-primary-600" />
                  </div>
                  <h3 className="text-lg font-bold text-gray-900 mb-2">{feature.title}</h3>
                  <p className="text-gray-500 text-sm">{feature.description}</p>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Core Values */}
      <section className="py-20 bg-gray-50">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-bold text-gray-900 mb-4">Our Core Values</h2>
            <p className="text-gray-600 max-w-2xl mx-auto">The principles that guide everything we do</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            {coreValues.map((value) => {
              const Icon = value.icon;
              return (
                <div key={value.title} className="flex items-start gap-4 p-6 bg-white rounded-2xl shadow-sm border border-gray-100">
                  <div className="w-12 h-12 bg-primary-100 rounded-xl flex items-center justify-center flex-shrink-0">
                    <Icon className="w-6 h-6 text-primary-600" />
                  </div>
                  <div>
                    <h3 className="text-xl font-bold text-gray-900 mb-2">{value.title}</h3>
                    <p className="text-gray-600">{value.description}</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Team Section */}
      <section className="py-20 bg-white">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-bold text-gray-900 mb-4">Meet Our Team</h2>
            <p className="text-gray-600 max-w-2xl mx-auto">The passionate people behind JobMatrix</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
            {team.map((member) => (
              <div
                key={member.name}
                className="group text-center bg-white rounded-2xl shadow-sm border border-gray-100 p-6 hover:shadow-lg transition-all duration-300"
              >
                <div className="relative inline-block mb-4">
                  <img
                    src={member.image}
                    alt={member.name}
                    className="w-24 h-24 rounded-full object-cover group-hover:scale-105 transition-transform duration-200"
                  />
                  <div className="absolute inset-0 bg-gradient-to-r from-primary-600 to-primary-500 rounded-full opacity-0 group-hover:opacity-10 transition-opacity duration-200" />
                </div>
                <h3 className="text-lg font-bold text-gray-900 mb-1">{member.name}</h3>
                <p className="text-sm text-primary-600 font-medium mb-3">{member.role}</p>
                <p className="text-sm text-gray-500 px-4">{member.bio}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA Section */}
      <section className="py-20 bg-gradient-to-r from-primary-600 to-primary-700 text-white">
        <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <h2 className="text-3xl md:text-4xl font-bold mb-6">
            Ready to Transform Your Career?
          </h2>
          <p className="text-white/90 mb-8 max-w-2xl mx-auto">
            Join thousands of professionals who have found their dream careers through JobMatrix
          </p>

          <div className="flex flex-col sm:flex-row gap-4 justify-center">
            <Link
              to="/register"
              className="inline-flex items-center gap-2 px-8 py-3 bg-white text-primary-600 font-semibold rounded-xl hover:bg-gray-100 transition-all duration-200 shadow-lg shadow-black/10"
            >
              Get Started Free
            </Link>
            <Link
              to="/"
              className="inline-flex items-center gap-2 px-8 py-3 bg-transparent border-2 border-white text-white font-semibold rounded-xl hover:bg-white hover:text-primary-600 transition-all duration-200"
            >
              Explore Jobs
            </Link>
          </div>

          <p className="text-sm text-white/80 mt-6">
            No credit card required. Join today and discover your next opportunity.
          </p>
        </div>
      </section>

    </div>
  );
}