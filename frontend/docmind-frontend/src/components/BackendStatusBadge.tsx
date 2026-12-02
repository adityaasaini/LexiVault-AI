import React, { useEffect, useState, useCallback } from 'react';
import { RefreshCw } from 'lucide-react';
import { checkBackendHealth } from '../services/api';
import { clsx } from 'clsx';

type BackendStatus = 'checking' | 'online' | 'offline';

interface BackendStatusBadgeProps {
  className?: string;
}

const BackendStatusBadge: React.FC<BackendStatusBadgeProps> = ({ className }) => {
  const [status, setStatus] = useState<BackendStatus>('checking');

  const verify = useCallback(async () => {
    setStatus('checking');
    const ok = await checkBackendHealth(8000);
    setStatus(ok ? 'online' : 'offline');
  }, []);

  useEffect(() => {
    verify();
    const interval = setInterval(verify, 30000);
    return () => clearInterval(interval);
  }, [verify]);

  return (
    <button
      type="button"
      onClick={verify}
      title={
        status === 'online'
          ? 'Backend is Online (click to re-check)'
          : status === 'checking'
          ? 'Waking up / checking backend server…'
          : 'Backend is Offline or sleeping on Render — click to wake up'
      }
      className={clsx(
        'inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full border text-[11px] font-medium transition-all cursor-pointer select-none',
        status === 'online' &&
          'bg-emerald-500/10 border-emerald-500/30 text-emerald-300 hover:bg-emerald-500/20',
        status === 'checking' &&
          'bg-amber-500/10 border-amber-500/30 text-amber-300 hover:bg-amber-500/20',
        status === 'offline' &&
          'bg-red-500/10 border-red-500/30 text-red-300 hover:bg-red-500/20',
        className
      )}
    >
      <span
        className={clsx(
          'w-2 h-2 rounded-full shrink-0',
          status === 'online' && 'bg-emerald-400 shadow-[0_0_6px_#34d399]',
          status === 'checking' && 'bg-amber-400 animate-pulse',
          status === 'offline' && 'bg-red-400'
        )}
      />
      <span>
        {status === 'online'
          ? 'Server Online'
          : status === 'checking'
          ? 'Waking Server…'
          : 'Server Offline'}
      </span>
      {status !== 'online' && (
        <RefreshCw className={clsx('w-3 h-3', status === 'checking' && 'animate-spin')} />
      )}
    </button>
  );
};

export default BackendStatusBadge;
