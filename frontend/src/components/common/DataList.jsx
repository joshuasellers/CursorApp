import React from 'react';
import './DataList.css';

/**
 * Generic data list component that can display any array of items.
 * Highly configurable through props for different use cases.
 * 
 * @param {Array} items - Array of items to display
 * @param {Function} renderItem - Function to render each item (item, index) => JSX
 * @param {Function} onItemClick - Callback when item is clicked (item) => void
 * @param {Function} onItemDelete - Callback when delete action is triggered (item) => void
 * @param {Function} onItemEdit - Callback when edit action is triggered (item) => void
 * @param {Function} onItemView - Callback when view action is triggered (item) => void
 * @param {Object} actions - Configuration for action buttons { showDelete, showEdit, showView, customActions }
 * @param {string} emptyMessage - Message to show when list is empty
 * @param {string} className - Additional CSS classes
 */
const DataList = ({
  items = [],
  renderItem,
  onItemClick,
  onItemDelete,
  onItemEdit,
  onItemView,
  actions = {
    showDelete: true,
    showEdit: false,
    showView: false,
    customActions: null,
  },
  emptyMessage = 'No items available',
  className = '',
}) => {
  if (!items || items.length === 0) {
    return (
      <div className={`data-list-container ${className}`}>
        <div className="data-list-empty">
          <p>{emptyMessage}</p>
        </div>
      </div>
    );
  }

  const defaultRenderItem = (item, index) => (
    <div key={item.id || index} className="data-list-item">
      <div className="data-list-item-content">
        {item.name || item.title || item.originalFileName || JSON.stringify(item)}
      </div>
    </div>
  );

  const handleItemClick = (item) => {
    if (onItemClick) {
      onItemClick(item);
    }
  };

  const handleDelete = (e, item) => {
    e.stopPropagation();
    if (onItemDelete) {
      onItemDelete(item);
    }
  };

  const handleEdit = (e, item) => {
    e.stopPropagation();
    if (onItemEdit) {
      onItemEdit(item);
    }
  };

  const handleView = (e, item) => {
    e.stopPropagation();
    if (onItemView) {
      onItemView(item);
    }
  };

  return (
    <div className={`data-list-container ${className}`}>
      <div className="data-list">
        {items.map((item, index) => {
          const itemContent = renderItem ? renderItem(item, index) : defaultRenderItem(item, index);
          
          return (
            <div
              key={item.id || index}
              className={`data-list-item ${onItemClick ? 'clickable' : ''}`}
              onClick={() => handleItemClick(item)}
            >
              <div className="data-list-item-content">
                {itemContent}
              </div>
              
              {(actions.showDelete || actions.showEdit || actions.showView || actions.customActions) && (
                <div className="data-list-item-actions">
                  {actions.showView && (
                    <button
                      className="action-button view-button"
                      onClick={(e) => handleView(e, item)}
                      title="View"
                    >
                      👁️
                    </button>
                  )}
                  {actions.showEdit && (
                    <button
                      className="action-button edit-button"
                      onClick={(e) => handleEdit(e, item)}
                      title="Edit"
                    >
                      ✏️
                    </button>
                  )}
                  {actions.showDelete && (
                    <button
                      className="action-button delete-button"
                      onClick={(e) => handleDelete(e, item)}
                      title="Delete"
                    >
                      🗑️
                    </button>
                  )}
                  {actions.customActions && actions.customActions(item, { handleDelete, handleEdit, handleView })}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default DataList;

