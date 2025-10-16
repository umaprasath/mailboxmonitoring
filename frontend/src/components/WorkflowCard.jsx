import React from 'react';
import { useNavigate } from 'react-router-dom';
import { FaEnvelope, FaExclamationTriangle, FaCalendar } from 'react-icons/fa';
import { format } from 'date-fns';

const WorkflowCard = ({ item }) => {
  const navigate = useNavigate();

  const getPriorityColor = (priority) => {
    const colors = {
      CRITICAL: 'border-l-red-500 bg-red-50',
      HIGH: 'border-l-orange-500 bg-orange-50',
      MEDIUM: 'border-l-yellow-500 bg-yellow-50',
      LOW: 'border-l-green-500 bg-green-50',
    };
    return colors[priority] || 'border-l-gray-500 bg-gray-50';
  };

  return (
    <div
      onClick={() => navigate(`/workflow/${item.id}`)}
      className={`bg-white rounded-lg shadow hover:shadow-lg transition-shadow cursor-pointer border-l-4 ${getPriorityColor(item.priority)} p-6`}
    >
      <div className="flex justify-between items-start mb-3">
        <div className="flex-1">
          <div className="flex items-center space-x-2 mb-2">
            <FaEnvelope className="text-gray-400" />
            <h3 className="text-lg font-semibold text-gray-900 truncate">
              {item.subject}
            </h3>
          </div>
          <p className="text-sm text-gray-600 mb-2">From: {item.senderEmail}</p>
        </div>
        {item.priority === 'CRITICAL' && (
          <FaExclamationTriangle className="text-red-500 text-xl" />
        )}
      </div>

      <div className="grid grid-cols-2 gap-3 text-sm">
        <div>
          <span className="text-gray-500">Case Type:</span>
          <p className="font-medium text-gray-900">{item.caseType?.replace(/_/g, ' ')}</p>
        </div>
        <div>
          <span className="text-gray-500">Status:</span>
          <p className="font-medium text-gray-900">{item.status?.replace(/_/g, ' ')}</p>
        </div>
      </div>

      {item.adverseEvent && (
        <div className="mt-3 pt-3 border-t border-gray-200">
          <span className="text-xs text-gray-500">Adverse Event:</span>
          <p className="text-sm text-gray-700 truncate">{item.adverseEvent}</p>
        </div>
      )}

      <div className="mt-3 flex items-center text-xs text-gray-500">
        <FaCalendar className="mr-1" />
        {item.emailReceivedDate ? format(new Date(item.emailReceivedDate), 'MMM dd, yyyy HH:mm') : 'N/A'}
      </div>
    </div>
  );
};

export default WorkflowCard;


