import React from 'react';
import './DataView.css';

/**
 * Generic data view component for displaying entity details.
 * Highly configurable through props.
 * 
 * @param {Object} data - The data object to display
 * @param {Array} fields - Array of field configurations for display
 * @param {Function} renderField - Custom render function for fields (field, value, data) => JSX
 * @param {string} title - Title for the view
 * @param {Function} onClose - Callback when close is clicked
 * @param {ReactNode} actions - Custom action buttons/component
 */
const DataView = ({
  data,
  fields = [],
  renderField,
  title = 'Details',
  onClose,
  actions = null,
}) => {
  if (!data) {
    return (
      <div className="data-view-container">
        <div className="data-view-empty">
          <p>No data to display</p>
        </div>
      </div>
    );
  }

  const defaultRenderField = (field, value) => {
    if (field.type === 'date' || field.type === 'datetime') {
      const date = new Date(value);
      value = date.toLocaleString();
    } else if (field.type === 'boolean') {
      value = value ? 'Yes' : 'No';
    } else if (field.format) {
      value = field.format(value, data);
    }

    return (
      <div key={field.name} className="data-view-field">
        <div className="data-view-field-label">{field.label || field.name}:</div>
        <div className="data-view-field-value">{value || '-'}</div>
      </div>
    );
  };

  const getFieldValue = (field) => {
    if (field.path) {
      // Support nested paths like "user.name"
      return field.path.split('.').reduce((obj, key) => obj?.[key], data);
    }
    return data[field.name];
  };

  return (
    <div className="data-view-container">
      <div className="data-view-header">
        <h2 className="data-view-title">{title}</h2>
        {onClose && (
          <button className="data-view-close" onClick={onClose} title="Close">
            ×
          </button>
        )}
      </div>
      
      <div className="data-view-content">
        {fields.length > 0 ? (
          fields.map(field => {
            const value = getFieldValue(field);
            return renderField 
              ? renderField(field, value, data)
              : defaultRenderField(field, value);
          })
        ) : (
          <div className="data-view-fields">
            {Object.entries(data).map(([key, value]) => (
              <div key={key} className="data-view-field">
                <div className="data-view-field-label">{key}:</div>
                <div className="data-view-field-value">
                  {typeof value === 'object' ? JSON.stringify(value, null, 2) : String(value)}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
      
      {actions && (
        <div className="data-view-actions">
          {actions}
        </div>
      )}
    </div>
  );
};

export default DataView;

