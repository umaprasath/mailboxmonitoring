import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { workflowApi } from '../services/api';
import { 
  FaExclamationTriangle, 
  FaClock, 
  FaCheckCircle, 
  FaUser,
  FaEnvelope,
  FaCalendar,
  FaSync
} from 'react-icons/fa';
import { format } from 'date-fns';
import toast from 'react-hot-toast';

const Dashboard = () => {
  const [workflowItems, setWorkflowItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('all');
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  useEffect(() => {
    const filterParam = searchParams.get('filter');
    if (filterParam) {
      setFilter(filterParam);
    }
  }, [searchParams]);

  const fetchWorkflowItems = async () => {
    setLoading(true);
    try {
      let response;
      if (filter === 'critical') {
        response = await workflowApi.getCriticalWorkflowItems();
      } else {
        response = await workflowApi.getAllWorkflowItems();
      }
      setWorkflowItems(response.data);
    } catch (error) {
      toast.error('Failed to fetch workflow items');
      console.error('Error fetching workflow items:', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchWorkflowItems();
    const interval = setInterval(fetchWorkflowItems, 10000); // Refresh every 10 seconds
    return () => clearInterval(interval);
  }, [filter]);

  const getPriorityColor = (priority) => {
    const colors = {
      CRITICAL: 'bg-red-100 text-red-800 border-red-200',
      HIGH: 'bg-orange-100 text-orange-800 border-orange-200',
      MEDIUM: 'bg-yellow-100 text-yellow-800 border-yellow-200',
      LOW: 'bg-green-100 text-green-800 border-green-200',
    };
    return colors[priority] || 'bg-gray-100 text-gray-800 border-gray-200';
  };

  const getPriorityIcon = (priority) => {
    if (priority === 'CRITICAL' || priority === 'HIGH') {
      return <FaExclamationTriangle className="inline mr-1" />;
    }
    return null;
  };

  const getStatusColor = (status) => {
    const colors = {
      NEW: 'bg-blue-100 text-blue-800',
      PENDING_REVIEW: 'bg-yellow-100 text-yellow-800',
      IN_REVIEW: 'bg-purple-100 text-purple-800',
      IN_ASSESSMENT: 'bg-indigo-100 text-indigo-800',
      COMPLETED: 'bg-green-100 text-green-800',
      ARCHIVED: 'bg-gray-100 text-gray-800',
    };
    return colors[status] || 'bg-gray-100 text-gray-800';
  };

  const getCaseTypeLabel = (caseType) => {
    const labels = {
      ADVERSE_EVENT: 'Adverse Event',
      PRODUCT_COMPLAINT: 'Product Complaint',
      PRODUCT_QUALITY: 'Product Quality',
      MEDICATION_ERROR: 'Medication Error',
      LACK_OF_EFFICACY: 'Lack of Efficacy',
      OVERDOSE: 'Overdose',
      PREGNANCY_EXPOSURE: 'Pregnancy Exposure',
      OTHER: 'Other',
    };
    return labels[caseType] || caseType;
  };

  const getStatistics = () => {
    const stats = {
      total: workflowItems.length,
      new: workflowItems.filter(item => item.status === 'NEW').length,
      critical: workflowItems.filter(item => item.priority === 'CRITICAL').length,
      inReview: workflowItems.filter(item => item.status === 'IN_REVIEW').length,
    };
    return stats;
  };

  const stats = getStatistics();

  return (
    <div>
      {/* Statistics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        <div className="bg-white rounded-lg shadow p-6 border-l-4 border-blue-500">
          <div className="flex justify-between items-start">
            <div>
              <p className="text-sm font-medium text-gray-600">Total Cases</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{stats.total}</p>
            </div>
            <div className="bg-blue-100 p-3 rounded-lg">
              <FaEnvelope className="text-blue-600 text-xl" />
            </div>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow p-6 border-l-4 border-green-500">
          <div className="flex justify-between items-start">
            <div>
              <p className="text-sm font-medium text-gray-600">New Cases</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{stats.new}</p>
            </div>
            <div className="bg-green-100 p-3 rounded-lg">
              <FaClock className="text-green-600 text-xl" />
            </div>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow p-6 border-l-4 border-red-500">
          <div className="flex justify-between items-start">
            <div>
              <p className="text-sm font-medium text-gray-600">Critical</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{stats.critical}</p>
            </div>
            <div className="bg-red-100 p-3 rounded-lg">
              <FaExclamationTriangle className="text-red-600 text-xl" />
            </div>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow p-6 border-l-4 border-purple-500">
          <div className="flex justify-between items-start">
            <div>
              <p className="text-sm font-medium text-gray-600">In Review</p>
              <p className="text-3xl font-bold text-gray-900 mt-2">{stats.inReview}</p>
            </div>
            <div className="bg-purple-100 p-3 rounded-lg">
              <FaUser className="text-purple-600 text-xl" />
            </div>
          </div>
        </div>
      </div>

      {/* Workflow Items Table */}
      <div className="bg-white rounded-lg shadow">
        <div className="px-6 py-4 border-b border-gray-200">
          <div className="flex justify-between items-center">
            <h2 className="text-xl font-semibold text-gray-900">
              {filter === 'critical' ? 'Critical Workflow Items' : 'All Workflow Items'}
            </h2>
            <button
              onClick={fetchWorkflowItems}
              className="text-sm text-blue-600 hover:text-blue-700 font-medium"
            >
              <FaSync className="inline mr-1" /> Refresh
            </button>
          </div>
        </div>

        {loading ? (
          <div className="flex justify-center items-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
          </div>
        ) : workflowItems.length === 0 ? (
          <div className="text-center py-12">
            <FaEnvelope className="mx-auto text-gray-400 text-6xl mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No workflow items found</h3>
            <p className="text-gray-500">New emails will automatically create workflow items</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    ID
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Subject
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Case Type
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Priority
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    From
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Received
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {workflowItems.map((item) => (
                  <tr
                    key={item.id}
                    onClick={() => navigate(`/workflow/${item.id}`)}
                    className="hover:bg-gray-50 cursor-pointer transition-colors"
                  >
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      #{item.id}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900 max-w-md truncate">
                      <div className="flex items-center">
                        <FaEnvelope className="text-gray-400 mr-2" />
                        {item.subject}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                      {getCaseTypeLabel(item.caseType)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 py-1 text-xs font-semibold rounded-full border ${getPriorityColor(item.priority)}`}>
                        {getPriorityIcon(item.priority)}
                        {item.priority}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 py-1 text-xs font-semibold rounded-full ${getStatusColor(item.status)}`}>
                        {item.status.replace(/_/g, ' ')}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                      {item.senderEmail}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      <div className="flex items-center">
                        <FaCalendar className="mr-2 text-gray-400" />
                        {item.emailReceivedDate ? format(new Date(item.emailReceivedDate), 'MMM dd, yyyy HH:mm') : 'N/A'}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Dashboard;

