export interface Site {
  id: string;
  title: string;
  url: string;
  description?: string;
  imageUrl?: string;
  orderIndex?: number;
  totalVisits?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface GlobalStat {
  portalViews: number;
}

export interface SiteStats {
  [key: string]: number;
}