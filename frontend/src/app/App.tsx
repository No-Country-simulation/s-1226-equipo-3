import { Navigate, Route, Routes } from 'react-router-dom';
import { AdminRoute } from '../features/auth/AdminRoute';
import { LoginPage } from '../features/auth/LoginPage';
import { ProtectedRoute } from '../features/auth/ProtectedRoute';
import { AppLayout } from './AppLayout';
import { AnalyticsPage } from '../features/analytics/AnalyticsPage';
import { ContactsPage } from '../features/contacts/ContactsPage';
import { InboxPage } from '../features/inbox/InboxPage';
import { SettingsPage } from '../features/settings/SettingsPage';
import { TasksPage } from '../features/tasks/TasksPage';

export function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
        <Route index element={<Navigate to="/inbox" replace />} />
        <Route path="/inbox" element={<InboxPage />} />
        <Route path="/contacts" element={<Navigate to="/contacts/leads" replace />} />
        <Route path="/contacts/leads" element={<ContactsPage type="lead" />} />
        <Route path="/contacts/clients" element={<ContactsPage type="client" />} />
        <Route path="/tasks" element={<TasksPage />} />
        <Route element={<AdminRoute />}>
          <Route path="/analytics" element={<AnalyticsPage />} />
          <Route path="/settings/*" element={<SettingsPage />} />
        </Route>
        <Route path="*" element={<Navigate to="/inbox" replace />} />
        </Route>
      </Route>
    </Routes>
  );
}
