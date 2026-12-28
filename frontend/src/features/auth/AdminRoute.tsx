import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useTenantAuth } from '../../app/TenantAuthProvider';

export function AdminRoute() {
  const { currentUser } = useTenantAuth();
  const location = useLocation();

  if (currentUser.role !== 'admin') {
    return <Navigate to="/inbox" replace state={{ from: location.pathname }} />;
  }

  return <Outlet />;
}
