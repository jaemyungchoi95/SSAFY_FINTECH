import React from 'react';
import { Outlet } from 'react-router-dom';

const OnboardingLayout: React.FC = () => {
  return (
    <div className="min-h-dvh bg-white">
      <Outlet />
    </div>
  );
};

export default OnboardingLayout;
