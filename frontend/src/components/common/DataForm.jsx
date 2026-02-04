import React, { useState, useEffect } from 'react';
import './DataForm.css';

/**
 * Generic form component for creating/editing entities.
 * Highly configurable through props.
 * 
 * @param {Object} initialData - Initial form data (for edit mode)
 * @param {Function} onSubmit - Callback when form is submitted (data) => void
 * @param {Function} onCancel - Callback when form is cancelled () => void
 * @param {Array} fields - Array of field configurations
 * @param {string} submitLabel - Label for submit button
 * @param {string} cancelLabel - Label for cancel button
 * @param {boolean} loading - Loading state
 * @param {string} error - Error message to display
 */
const DataForm = ({
  initialData = {},
  onSubmit,
  onCancel,
  fields = [],
  submitLabel = 'Submit',
  cancelLabel = 'Cancel',
  loading = false,
  error = null,
}) => {
  const [formData, setFormData] = useState(initialData);
  const [errors, setErrors] = useState({});

  useEffect(() => {
    setFormData(initialData);
  }, [initialData]);

  const handleChange = (fieldName, value) => {
    setFormData(prev => ({
      ...prev,
      [fieldName]: value,
    }));
    
    // Clear error for this field
    if (errors[fieldName]) {
      setErrors(prev => {
        const newErrors = { ...prev };
        delete newErrors[fieldName];
        return newErrors;
      });
    }
  };

  const validate = () => {
    const newErrors = {};
    
    fields.forEach(field => {
      if (field.required && !formData[field.name]) {
        newErrors[field.name] = `${field.label} is required`;
      }
      
      if (field.validate) {
        const validationError = field.validate(formData[field.name], formData);
        if (validationError) {
          newErrors[field.name] = validationError;
        }
      }
    });
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    
    if (validate() && onSubmit) {
      onSubmit(formData);
    }
  };

  const renderField = (field) => {
    const value = formData[field.name] || '';
    const fieldError = errors[field.name];
    
    switch (field.type) {
      case 'text':
      case 'email':
      case 'password':
      case 'number':
        return (
          <div key={field.name} className="form-field">
            <label htmlFor={field.name}>
              {field.label}
              {field.required && <span className="required">*</span>}
            </label>
            <input
              type={field.type}
              id={field.name}
              name={field.name}
              value={value}
              onChange={(e) => handleChange(field.name, e.target.value)}
              placeholder={field.placeholder}
              disabled={loading}
              className={fieldError ? 'error' : ''}
            />
            {fieldError && <span className="field-error">{fieldError}</span>}
            {field.helpText && <span className="field-help">{field.helpText}</span>}
          </div>
        );
      
      case 'textarea':
        return (
          <div key={field.name} className="form-field">
            <label htmlFor={field.name}>
              {field.label}
              {field.required && <span className="required">*</span>}
            </label>
            <textarea
              id={field.name}
              name={field.name}
              value={value}
              onChange={(e) => handleChange(field.name, e.target.value)}
              placeholder={field.placeholder}
              disabled={loading}
              rows={field.rows || 4}
              className={fieldError ? 'error' : ''}
            />
            {fieldError && <span className="field-error">{fieldError}</span>}
            {field.helpText && <span className="field-help">{field.helpText}</span>}
          </div>
        );
      
      case 'select':
        return (
          <div key={field.name} className="form-field">
            <label htmlFor={field.name}>
              {field.label}
              {field.required && <span className="required">*</span>}
            </label>
            <select
              id={field.name}
              name={field.name}
              value={value}
              onChange={(e) => handleChange(field.name, e.target.value)}
              disabled={loading}
              className={fieldError ? 'error' : ''}
            >
              <option value="">Select {field.label}</option>
              {field.options?.map(option => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
            {fieldError && <span className="field-error">{fieldError}</span>}
            {field.helpText && <span className="field-help">{field.helpText}</span>}
          </div>
        );
      
      case 'checkbox':
        return (
          <div key={field.name} className="form-field checkbox-field">
            <label>
              <input
                type="checkbox"
                name={field.name}
                checked={!!formData[field.name]}
                onChange={(e) => handleChange(field.name, e.target.checked)}
                disabled={loading}
              />
              {field.label}
              {field.required && <span className="required">*</span>}
            </label>
            {fieldError && <span className="field-error">{fieldError}</span>}
            {field.helpText && <span className="field-help">{field.helpText}</span>}
          </div>
        );
      
      default:
        return field.render ? field.render(field, formData, handleChange, errors[field.name]) : null;
    }
  };

  return (
    <form className="data-form" onSubmit={handleSubmit}>
      {error && (
        <div className="form-error">
          {error}
        </div>
      )}
      
      <div className="form-fields">
        {fields.map(renderField)}
      </div>
      
      <div className="form-actions">
        <button type="submit" disabled={loading} className="submit-button">
          {loading ? 'Submitting...' : submitLabel}
        </button>
        {onCancel && (
          <button type="button" onClick={onCancel} disabled={loading} className="cancel-button">
            {cancelLabel}
          </button>
        )}
      </div>
    </form>
  );
};

export default DataForm;

