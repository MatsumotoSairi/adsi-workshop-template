export type Role = 'EMPLOYEE' | 'MANAGER' | 'ADMIN';
export type RequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export interface Department {
  id: number;
  name: string;
}

export interface User {
  id: number;
  name: string;
  email: string;
  department: Department;
  jobTitle: string;
  role: Role;
}

export interface AttendanceRecord {
  id: number | null;
  workDate: string;
  clockIn: string | null;
  clockOut: string | null;
  workMinutes: number | null;
  overtimeMinutes: number | null;
}

export interface MonthlyAttendance {
  year: number;
  month: number;
  records: AttendanceRecord[];
}

export interface OvertimeRequestResponse {
  id: number;
  applicantName: string;
  targetDate: string;
  expectedMinutes: number;
  reason: string;
  status: RequestStatus;
  rejectionComment: string | null;
  createdAt: string;
  decidedAt: string | null;
}

export interface Employee {
  id: number;
  name: string;
  email: string;
  department: Department;
  jobTitle: string;
  role: Role;
  active: boolean;
}

export interface ErrorResponse {
  error: string;
  message: string;
  details?: { field: string; message: string }[];
}
