export interface EventItem {
  id: number;
  title: string;
  description: string | null;
  eventDateTime: string;
  location: string;
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface EventPage {
  content: EventItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface EventWrite {
  title: string;
  description: string | null;
  eventDateTime: string;
  location: string;
}

export interface EventUpdate extends EventWrite {
  version: number;
}

export interface FieldViolation {
  field: string;
  message: string;
}

export interface ApiProblem {
  title: string;
  detail: string;
  status: number;
  errors?: FieldViolation[];
}
