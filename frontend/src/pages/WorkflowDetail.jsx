import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { workflowApi } from '../services/api';
import { 
  FaArrowLeft, 
  FaUser, 
  FaExclamationTriangle,
  FaCapsules,
  FaUserMd,
  FaNotesMedical,
  FaCalendar,
  FaEdit,
  FaSave,
  FaTimes
} from 'react-icons/fa';
import { format } from 'date-fns';
import toast from 'react-hot-toast';

const WorkflowDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [workflowItem, setWorkflowItem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editingStatus, setEditingStatus] = useState(false);
  const [selectedStatus, setSelectedStatus] = useState('');
  const [assignedTo, setAssignedTo] = useState('');
  const [newNote, setNewNote] = useState('');

  const statuses = [
    'NEW', 'PENDING_REVIEW', 'IN_REVIEW', 'REQUIRES_INFORMATION',
    'IN_ASSESSMENT', 'APPROVED', 'REJECTED', 'COMPLETED', 'ARCHIVED'
  ];

  useEffect(() => {
    fetchWorkflowItem();
  }, [id]);

  const fetchWorkflowItem = async () => {
    try {
      const response = await workflowApi.getWorkflowItemById(id);
      setWorkflowItem(response.data);
      setSelectedStatus(response.data.status);
      setAssignedTo(response.data.assignedTo || '');
    } catch (error) {
      toast.error('Failed to fetch workflow item');
      console.error('Error:', error);
    } finally {
      setLoading(false);
    }
  };

  const updateStatus = async () => {
    try {
      await workflowApi.updateWorkflowStatus(id, selectedStatus);
      toast.success('Status updated successfully');
      setEditingStatus(false);
      fetchWorkflowItem();
    } catch (error) {
      toast.error('Failed to update status');
    }
  };

  const assignToUser = async () => {
    if (!assignedTo.trim()) {
      toast.error('Please enter an email or username');
      return;
    }
    try {
      await workflowApi.assignWorkflowItem(id, assignedTo);
      toast.success('Workflow item assigned successfully');
      fetchWorkflowItem();
    } catch (error) {
      toast.error('Failed to assign workflow item');
    }
  };

  const addNote = async () => {
    if (!newNote.trim()) {
      toast.error('Please enter a note');
      return;
    }
    try {
      await workflowApi.addProcessingNotes(id, newNote);
      toast.success('Note added successfully');
      setNewNote('');
      fetchWorkflowItem();
    } catch (error) {
      toast.error('Failed to add note');
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!workflowItem) {
    return (
      <div className="text-center py-12">
        <h2 className="text-2xl font-bold text-gray-900">Workflow item not found</h2>
      </div>
    );
  }

  return (
    <div>
      {/* Back Button */}
      <button
        onClick={() => navigate('/')}
        className="flex items-center space-x-2 text-gray-600 hover:text-gray-900 mb-6"
      >
        <FaArrowLeft />
        <span>Back to Dashboard</span>
      </button>

      {/* Header */}
      <div className="bg-white rounded-lg shadow-lg p-6 mb-6">
        <div className="flex justify-between items-start mb-4">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 mb-2">
              Workflow Case #{workflowItem.id}
            </h1>
            <p className="text-gray-600">{workflowItem.subject}</p>
          </div>
          <div className="flex items-center space-x-2">
            <span className={`px-3 py-1 text-sm font-semibold rounded-full border ${
              workflowItem.priority === 'CRITICAL' ? 'bg-red-100 text-red-800 border-red-200' :
              workflowItem.priority === 'HIGH' ? 'bg-orange-100 text-orange-800 border-orange-200' :
              workflowItem.priority === 'MEDIUM' ? 'bg-yellow-100 text-yellow-800 border-yellow-200' :
              'bg-green-100 text-green-800 border-green-200'
            }`}>
              {workflowItem.priority === 'CRITICAL' && <FaExclamationTriangle className="inline mr-1" />}
              {workflowItem.priority}
            </span>
          </div>
        </div>

        {/* Status Management */}
        <div className="border-t pt-4 mt-4">
          <div className="flex items-center space-x-4">
            <span className="text-sm font-medium text-gray-700">Status:</span>
            {editingStatus ? (
              <>
                <select
                  value={selectedStatus}
                  onChange={(e) => setSelectedStatus(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  {statuses.map(status => (
                    <option key={status} value={status}>{status.replace(/_/g, ' ')}</option>
                  ))}
                </select>
                <button
                  onClick={updateStatus}
                  className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 flex items-center space-x-2"
                >
                  <FaSave />
                  <span>Save</span>
                </button>
                <button
                  onClick={() => {
                    setEditingStatus(false);
                    setSelectedStatus(workflowItem.status);
                  }}
                  className="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 flex items-center space-x-2"
                >
                  <FaTimes />
                  <span>Cancel</span>
                </button>
              </>
            ) : (
              <>
                <span className={`px-3 py-1 text-sm font-semibold rounded-full ${
                  workflowItem.status === 'NEW' ? 'bg-blue-100 text-blue-800' :
                  workflowItem.status === 'IN_REVIEW' ? 'bg-purple-100 text-purple-800' :
                  workflowItem.status === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                  'bg-gray-100 text-gray-800'
                }`}>
                  {workflowItem.status.replace(/_/g, ' ')}
                </span>
                <button
                  onClick={() => setEditingStatus(true)}
                  className="text-blue-600 hover:text-blue-700 text-sm font-medium flex items-center space-x-1"
                >
                  <FaEdit />
                  <span>Change Status</span>
                </button>
              </>
            )}
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Content */}
        <div className="lg:col-span-2 space-y-6">
          {/* Email Information */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Email Information</h3>
            <dl className="grid grid-cols-1 gap-4">
              <div>
                <dt className="text-sm font-medium text-gray-500">From</dt>
                <dd className="mt-1 text-sm text-gray-900">{workflowItem.senderEmail}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Received Date</dt>
                <dd className="mt-1 text-sm text-gray-900 flex items-center">
                  <FaCalendar className="mr-2 text-gray-400" />
                  {workflowItem.emailReceivedDate ? 
                    format(new Date(workflowItem.emailReceivedDate), 'MMMM dd, yyyy HH:mm:ss') : 'N/A'}
                </dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Email Content</dt>
                <dd className="mt-2">
                  <div className="bg-gray-50 p-4 rounded-lg border border-gray-200 max-h-96 overflow-y-auto">
                    <pre className="text-sm text-gray-700 whitespace-pre-wrap font-sans">
                      {workflowItem.plainTextBody || workflowItem.emailBody || 'No content available'}
                    </pre>
                  </div>
                </dd>
              </div>
            </dl>
          </div>

          {/* Pharmacovigilance Details */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
              <FaNotesMedical className="mr-2 text-blue-600" />
              Pharmacovigilance Details
            </h3>
            <dl className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <dt className="text-sm font-medium text-gray-500">Case Type</dt>
                <dd className="mt-1 text-sm text-gray-900 font-medium">
                  {workflowItem.caseType ? workflowItem.caseType.replace(/_/g, ' ') : 'Not classified'}
                </dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Patient Identifier</dt>
                <dd className="mt-1 text-sm text-gray-900">
                  {workflowItem.patientIdentifier || 'Not provided'}
                </dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 flex items-center">
                  <FaCapsules className="mr-2" />
                  Suspected Product
                </dt>
                <dd className="mt-1 text-sm text-gray-900">
                  {workflowItem.suspectedProduct || 'Not identified'}
                </dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 flex items-center">
                  <FaUserMd className="mr-2" />
                  Reporter Type
                </dt>
                <dd className="mt-1 text-sm text-gray-900">
                  {workflowItem.reporterType || 'Unknown'}
                </dd>
              </div>
              <div className="md:col-span-2">
                <dt className="text-sm font-medium text-gray-500">Adverse Event</dt>
                <dd className="mt-1 text-sm text-gray-900">
                  {workflowItem.adverseEvent || 'Not specified'}
                </dd>
              </div>
              {workflowItem.medicalHistory && (
                <div className="md:col-span-2">
                  <dt className="text-sm font-medium text-gray-500">Medical History</dt>
                  <dd className="mt-1 text-sm text-gray-900">
                    {workflowItem.medicalHistory}
                  </dd>
                </div>
              )}
              {workflowItem.extractedKeywords && (
                <div className="md:col-span-2">
                  <dt className="text-sm font-medium text-gray-500">Extracted Keywords</dt>
                  <dd className="mt-1">
                    <div className="flex flex-wrap gap-2">
                      {workflowItem.extractedKeywords.split(',').map((keyword, idx) => (
                        <span key={idx} className="px-2 py-1 bg-blue-50 text-blue-700 text-xs rounded-full border border-blue-200">
                          {keyword.trim()}
                        </span>
                      ))}
                    </div>
                  </dd>
                </div>
              )}
            </dl>
          </div>
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {/* Assignment */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
              <FaUser className="mr-2 text-blue-600" />
              Assignment
            </h3>
            <div className="space-y-3">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Assigned To
                </label>
                <input
                  type="text"
                  value={assignedTo}
                  onChange={(e) => setAssignedTo(e.target.value)}
                  placeholder="user@example.com"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
              <button
                onClick={assignToUser}
                className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 font-medium"
              >
                Assign
              </button>
              {workflowItem.assignedTo && (
                <p className="text-sm text-gray-600">
                  Currently assigned to: <span className="font-medium">{workflowItem.assignedTo}</span>
                </p>
              )}
            </div>
          </div>

          {/* Processing Notes */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Processing Notes</h3>
            <div className="space-y-3">
              <textarea
                value={newNote}
                onChange={(e) => setNewNote(e.target.value)}
                placeholder="Add processing notes..."
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
              <button
                onClick={addNote}
                className="w-full px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 font-medium"
              >
                Add Note
              </button>
            </div>
            
            {workflowItem.processingNotes && (
              <div className="mt-4 pt-4 border-t border-gray-200">
                <h4 className="text-sm font-medium text-gray-700 mb-2">Previous Notes:</h4>
                <div className="bg-gray-50 p-3 rounded-lg max-h-64 overflow-y-auto">
                  <pre className="text-xs text-gray-700 whitespace-pre-wrap font-sans">
                    {workflowItem.processingNotes}
                  </pre>
                </div>
              </div>
            )}
          </div>

          {/* Metadata */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Metadata</h3>
            <dl className="space-y-3">
              <div>
                <dt className="text-xs font-medium text-gray-500">Created At</dt>
                <dd className="mt-1 text-sm text-gray-900">
                  {workflowItem.createdAt ? format(new Date(workflowItem.createdAt), 'PPpp') : 'N/A'}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-gray-500">Last Updated</dt>
                <dd className="mt-1 text-sm text-gray-900">
                  {workflowItem.lastUpdatedAt ? format(new Date(workflowItem.lastUpdatedAt), 'PPpp') : 'N/A'}
                </dd>
              </div>
              {workflowItem.processedAt && (
                <div>
                  <dt className="text-xs font-medium text-gray-500">Processed At</dt>
                  <dd className="mt-1 text-sm text-gray-900">
                    {format(new Date(workflowItem.processedAt), 'PPpp')}
                  </dd>
                </div>
              )}
              {workflowItem.attachmentInfo && (
                <div>
                  <dt className="text-xs font-medium text-gray-500">Attachments</dt>
                  <dd className="mt-1 text-sm text-gray-900">
                    {workflowItem.attachmentInfo}
                  </dd>
                </div>
              )}
            </dl>
          </div>
        </div>
      </div>
    </div>
  );
};

export default WorkflowDetail;


