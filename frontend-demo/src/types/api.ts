export type Role = "VOLUNTEER" | "NGO_ADMIN" | "CITIZEN" | "ADMIN";
export type AuthProvider = "LOCAL" | "GOOGLE";
export type NgoVerificationStatus = "PENDING" | "VERIFIED" | "REJECTED";
export type OpportunityCategory =
  | "RESCUE_OPERATION"
  | "SHELTER_CARE"
  | "MEDICAL_AID"
  | "ADOPTION_DRIVE"
  | "AWARENESS";
export type UrgencyLevel = "EMERGENCY" | "HIGH" | "NORMAL";
export type OpportunityStatus = "DRAFT" | "UPCOMING" | "ONGOING" | "COMPLETED" | "CANCELLED";
export type ApplicationStatus = "PENDING" | "ACCEPTED" | "REJECTED" | "WITHDRAWN";
export type AttendanceStatus = "REGISTERED" | "PRESENT" | "ABSENT" | "ATTENDED" | "NO_SHOW" | "COMPLETED";
export type RescueCaseStatus = "REPORTED" | "UNDER_REVIEW" | "ASSIGNED" | "RESOLVED" | "REJECTED";
export type ImpactTier = "NEWCOMER" | "COMMUNITY_HERO" | "GUARDIAN_ANGEL";

export interface UserResponse {
  id: number;
  fullName: string;
  email: string;
  phone?: string;
  provider: AuthProvider;
  role: Role;
  skills?: string;
  city?: string;
  latitude?: number;
  longitude?: number;
  availableForRescue: boolean;
  active?: boolean;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserResponse;
}

export interface NgoProfileResponse {
  id: number;
  organizationName: string;
  registrationNumber: string;
  missionStatement?: string;
  description?: string;
  contactEmail: string;
  contactPhone?: string;
  websiteUrl?: string;
  logoUrl?: string;
  address?: string;
  city?: string;
  latitude?: number;
  longitude?: number;
  verified: boolean;
  verificationStatus?: NgoVerificationStatus;
  rejectionReason?: string | null;
  adminUserId: number;
  createdAt: string;
  updatedAt: string;
}

export interface NgoRegistrationResponse extends AuthResponse {
  ngo: NgoProfileResponse;
}

export interface OpportunityResponse {
  id: number;
  ngoId: number;
  ngoName: string;
  ngoCity?: string;
  title: string;
  description: string;
  category: OpportunityCategory;
  urgency: UrgencyLevel;
  locationAddress?: string;
  city: string;
  latitude?: number;
  longitude?: number;
  startDateTime: string;
  endDateTime: string;
  applicationDeadline: string;
  maxVolunteers: number;
  acceptedVolunteersCount: number;
  creditedHours: number;
  status: OpportunityStatus;
  bannerImageUrl?: string;
  requirements?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CompletedOpportunityResponse {
  id: number;
  title: string;
  description: string;
  category: OpportunityCategory;
  city: string;
  startDateTime: string;
  endDateTime: string;
  creditedHours: number;
  bannerImageUrl?: string;
  ngoId: number;
  ngoName: string;
  ngoLogoUrl?: string;
  volunteerCount: number;
  impactSummary: string;
}

export interface VolunteerApplicationResponse {
  id: number;
  opportunityId: number;
  opportunityTitle: string;
  ngoId: number;
  ngoName: string;
  volunteerId: number;
  volunteerName: string;
  volunteerEmail: string;
  status: ApplicationStatus;
  motivationNote?: string;
  appliedAt: string;
  reviewedAt?: string;
  reviewedByNgoNotes?: string;
}

export interface ParticipationRecordResponse {
  id: number;
  applicationId: number;
  volunteerId: number;
  volunteerName: string;
  volunteerEmail: string;
  opportunityId: number;
  opportunityTitle: string;
  opportunityCategory: OpportunityCategory;
  ngoId: number;
  ngoName: string;
  hoursLogged: number;
  attendanceStatus: AttendanceStatus;
  ngoFeedback?: string;
  completedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface MonthlyHoursDto {
  month: string;
  hours: number;
}

export interface RecentActivityDto {
  opportunityId: number;
  opportunityTitle: string;
  ngoName: string;
  completedAt: string;
  hoursContributed: number;
  ngoFeedback?: string;
  category: OpportunityCategory;
}

export interface VolunteerDashboardResponse {
  totalHoursContributed: number;
  completedActivitiesCount: number;
  upcomingActivitiesCount: number;
  pendingApplicationsCount: number;
  impactTier: ImpactTier;
  hoursByCategory: Record<OpportunityCategory, number>;
  monthlyHoursTrend: MonthlyHoursDto[];
  recentCompletedActivities: RecentActivityDto[];
}

export interface PublicStatsResponse {
  totalVolunteers: number;
  verifiedNgosCount: number;
  completedInitiativesCount: number;
  totalHoursServed: number;
}

export interface RescueCaseResponse {
  id: number;
  reporterId?: number | null;
  animalType: string;
  description: string;
  locationAddress: string;
  city: string;
  latitude?: number;
  longitude?: number;
  contactName: string;
  contactPhone: string;
  urgency: UrgencyLevel;
  status: RescueCaseStatus;
  assignedNgoId?: number | null;
  assignedNgoName?: string | null;
  imageUrl?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

// Request payloads
export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
  phone?: string;
  role?: "VOLUNTEER" | "CITIZEN" | "ADMIN";
  skills?: string;
  city?: string;
  availableForRescue?: boolean;
  securityQuestion?: string;
  securityAnswer?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface NgoRegisterRequest {
  adminFullName: string;
  adminEmail: string;
  password: string;
  adminPhone?: string;
  organizationName: string;
  registrationNumber: string;
  missionStatement?: string;
  description?: string;
  contactEmail: string;
  contactPhone?: string;
  websiteUrl?: string;
  address?: string;
  city?: string;
  securityQuestion?: string;
  securityAnswer?: string;
}

export interface OpportunityRequest {
  title: string;
  description: string;
  category: OpportunityCategory;
  urgency?: UrgencyLevel;
  locationAddress?: string;
  city: string;
  startDateTime: string;
  endDateTime: string;
  applicationDeadline: string;
  maxVolunteers: number;
  creditedHours: number;
  status?: OpportunityStatus;
  bannerImageUrl?: string;
  requirements?: string;
}

export interface AdminDashboardResponse {
  totalUsers: number;
  totalNgos: number;
  pendingNgos: number;
  verifiedNgos: number;
  rejectedNgos: number;
  totalVolunteers: number;
  totalEvents: number;
  totalApplications: number;
  totalParticipations: number;
}

export interface RescueCaseRequest {
  animalType: string;
  description: string;
  locationAddress: string;
  city: string;
  contactName: string;
  contactPhone: string;
  urgency?: UrgencyLevel;
  imageUrl?: string;
}

export interface UpdateProfileRequest {
  fullName: string;
  phone?: string;
  city?: string;
  skills?: string;
  availableForRescue?: boolean;
}
