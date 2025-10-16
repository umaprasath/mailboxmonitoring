import React, { useState, useEffect } from 'react';
import { emailMonitorApi } from '../services/api';
import { FaSync, FaCheckCircle, FaExclamationCircle } from 'react-icons/fa';
import toast from 'react-hot-toast';

const EmailMonitorStatus = () => {
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);
  const [triggering, setTriggering] = useState(false);

  const fetchStatus = async () => {
    try {
      const response = await emailMonitorApi.getMonitoringStatus();
      setStatus(response.data);
    } catch (error) {
      console.error('Error fetching monitoring status:', error);
    }
  };

  const triggerEmailCheck = async () => {
    setTriggering(true);
    try {
      const response = await emailMonitorApi.triggerEmailCheck();
      toast.success('Email check triggered successfully!');
      setStatus(response.data);
    } catch (error) {
      toast.error('Failed to trigger email check');
      console.error('Error triggering email check:', error);
    } finally {
      setTriggering(false);
    }
  };

  useEffect(() => {
    fetchStatus();
    const interval = setInterval(fetchStatus, 30000); // Refresh every 30 seconds
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="flex items-center space-x-4">
      {/* Status Indicator */}
      <div className="flex items-center space-x-2 px-3 py-2 bg-gray-50 rounded-lg border border-gray-200">
        {status?.status === 'active' ? (
          <>
            <FaCheckCircle className="text-green-500 animate-pulse" />
            <span className="text-sm font-medium text-gray-700">Monitoring Active</span>
          </>
        ) : (
          <>
            <FaExclamationCircle className="text-red-500" />
            <span className="text-sm font-medium text-gray-700">Monitoring Inactive</span>
          </>
        )}
      </div>

      {/* Manual Trigger Button */}
      <button
        onClick={triggerEmailCheck}
        disabled={triggering}
        className="flex items-center space-x-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
      >
        <FaSync className={triggering ? 'animate-spin' : ''} />
        <span className="text-sm font-medium">
          {triggering ? 'Checking...' : 'Check Emails Now'}
        </span>
      </button>
    </div>
  );
};

export default EmailMonitorStatus;


