import React from 'react';
import { Link } from 'react-router-dom';
import { FaEnvelope, FaExclamationTriangle, FaChartBar } from 'react-icons/fa';
import EmailMonitorStatus from './EmailMonitorStatus';

const Layout = ({ children }) => {
  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow-sm border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center py-4">
            <div className="flex items-center space-x-3">
              <div className="bg-blue-600 p-2 rounded-lg">
                <FaEnvelope className="text-white text-2xl" />
              </div>
              <div>
                <h1 className="text-2xl font-bold text-gray-900">
                  Pharmacovigilance Workflow
                </h1>
                <p className="text-sm text-gray-500">Email-based case management system</p>
              </div>
            </div>
            
            <EmailMonitorStatus />
          </div>
        </div>
      </header>

      {/* Navigation */}
      <nav className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex space-x-8">
            <Link
              to="/"
              className="px-3 py-4 text-sm font-medium text-gray-700 hover:text-blue-600 border-b-2 border-transparent hover:border-blue-600 transition-colors"
            >
              <div className="flex items-center space-x-2">
                <FaChartBar />
                <span>Dashboard</span>
              </div>
            </Link>
            <Link
              to="/?filter=critical"
              className="px-3 py-4 text-sm font-medium text-gray-700 hover:text-red-600 border-b-2 border-transparent hover:border-red-600 transition-colors"
            >
              <div className="flex items-center space-x-2">
                <FaExclamationTriangle />
                <span>Critical Cases</span>
              </div>
            </Link>
          </div>
        </div>
      </nav>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {children}
      </main>

      {/* Footer */}
      <footer className="bg-white border-t border-gray-200 mt-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <p className="text-center text-sm text-gray-500">
            © 2025 Pharmacovigilance Workflow System. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  );
};

export default Layout;


