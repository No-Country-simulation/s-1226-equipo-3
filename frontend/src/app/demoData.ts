import type {
  Contact,
  Message,
  Organization,
  SavedContactView,
  Task,
} from '../shared/types/crm.types';

export interface TenantDemoData {
  organization: Organization;
  contacts: Contact[];
  messages: Message[];
  tasks: Task[];
  savedViews: SavedContactView[];
}

export const demoTenants: TenantDemoData[] = [
  {
    organization: {
      id: 'org-a',
      name: 'Empresa A',
      slug: 'empresa-a',
      settings: {
        funnelStatuses: ['Nuevo', 'Contactado', 'En negociación', 'Ganado'],
        availableTags: ['Prioridad', 'Demo agendada', 'Inbound', 'Renovación'],
        channels: {
          whatsapp: { connected: true, label: 'WhatsApp Business' },
          email: { connected: true, label: 'Correo comercial' },
        },
      },
    },
    contacts: [
      {
        id: 'a-1',
        organizationId: 'org-a',
        fullName: 'Valentina Rojas',
        email: 'valentina@acme.co',
        phone: '+57 310 555 0182',
        type: 'lead',
        commercialStatus: 'En negociación',
        assignedToUserId: 'user-a',
        tags: ['Prioridad', 'Demo agendada'],
      },
      {
        id: 'a-2',
        organizationId: 'org-a',
        fullName: 'Mateo Fernández',
        email: 'mateo@northstar.io',
        phone: '+57 315 222 4010',
        type: 'client',
        commercialStatus: 'Activo',
        assignedToUserId: 'user-a',
        tags: ['Renovación'],
      },
      {
        id: 'a-3',
        organizationId: 'org-a',
        fullName: 'Camila Torres',
        email: 'camila@orbit.com',
        phone: '+57 300 555 7712',
        type: 'lead',
        commercialStatus: 'Contactado',
        assignedToUserId: null,
        tags: ['Inbound'],
      },
      {
        id: 'a-4',
        organizationId: 'org-a',
        fullName: 'Santiago Gil',
        email: 'santiago@lumina.co',
        phone: '+57 320 441 9210',
        type: 'client',
        commercialStatus: 'En seguimiento',
        assignedToUserId: 'user-a',
        tags: ['Prioridad'],
      },
    ],
    messages: [
      {
        id: 'am-1',
        organizationId: 'org-a',
        contactId: 'a-1',
        channel: 'whatsapp',
        direction: 'inbound',
        body: '¡Hola! ¿Podemos revisar la propuesta esta semana?',
        createdAt: new Date().toISOString(),
      },
      {
        id: 'am-2',
        organizationId: 'org-a',
        contactId: 'a-2',
        channel: 'email',
        direction: 'inbound',
        body: 'Gracias por el acompañamiento durante la implementación.',
        createdAt: new Date(Date.now() - 3_600_000).toISOString(),
      },
    ],
    tasks: [
      {
        id: 'at-1',
        organizationId: 'org-a',
        contactId: 'a-1',
        assignedToUserId: 'user-a',
        title: 'Enviar propuesta comercial',
        dueDate: new Date().toISOString(),
        completed: false,
      },
      {
        id: 'at-2',
        organizationId: 'org-a',
        contactId: 'a-2',
        assignedToUserId: 'user-a',
        title: 'Revisar renovación de contrato',
        dueDate: new Date(Date.now() + 86_400_000).toISOString(),
        completed: false,
      },
      {
        id: 'at-3',
        organizationId: 'org-a',
        contactId: 'a-3',
        assignedToUserId: 'user-a',
        title: 'Compartir caso de éxito',
        dueDate: new Date(Date.now() + 172_800_000).toISOString(),
        completed: true,
      },
    ],
    savedViews: [
      { id: 'av-1', organizationId: 'org-a', name: 'Leads prioritarios', type: 'lead', status: 'En negociación' },
      { id: 'av-2', organizationId: 'org-a', name: 'Clientes activos', type: 'client', status: 'Activo' },
    ],
  },
  {
    organization: {
      id: 'org-b',
      name: 'Empresa B',
      slug: 'empresa-b',
      settings: {
        funnelStatuses: ['Por calificar', 'Descubrimiento', 'Propuesta', 'Cerrado'],
        availableTags: ['Webinar', 'Retail', 'VIP', 'Referido'],
        channels: {
          whatsapp: { connected: false, label: 'WhatsApp pendiente' },
          email: { connected: true, label: 'Correo de ventas' },
        },
      },
    },
    contacts: [
      {
        id: 'b-1',
        organizationId: 'org-b',
        fullName: 'Lucía Herrera',
        email: 'lucia@verde.mx',
        phone: '+52 55 2100 4001',
        type: 'lead',
        commercialStatus: 'Descubrimiento',
        assignedToUserId: 'user-b',
        tags: ['Retail', 'Webinar'],
      },
      {
        id: 'b-2',
        organizationId: 'org-b',
        fullName: 'Diego Navarro',
        email: 'diego@bosque.mx',
        phone: '+52 55 5550 8100',
        type: 'client',
        commercialStatus: 'Cerrado',
        assignedToUserId: 'user-b',
        tags: ['VIP'],
      },
      {
        id: 'b-3',
        organizationId: 'org-b',
        fullName: 'Renata Cruz',
        email: 'renata@flora.mx',
        phone: '+52 55 8891 3310',
        type: 'lead',
        commercialStatus: 'Por calificar',
        assignedToUserId: null,
        tags: ['Referido'],
      },
    ],
    messages: [
      {
        id: 'bm-1',
        organizationId: 'org-b',
        contactId: 'b-1',
        channel: 'email',
        direction: 'inbound',
        body: 'Nos interesa conocer el plan para tiendas físicas.',
        createdAt: new Date().toISOString(),
      },
    ],
    tasks: [
      {
        id: 'bt-1',
        organizationId: 'org-b',
        contactId: 'b-1',
        assignedToUserId: 'user-b',
        title: 'Preparar propuesta para retail',
        dueDate: new Date(Date.now() + 86_400_000).toISOString(),
        completed: false,
      },
      {
        id: 'bt-2',
        organizationId: 'org-b',
        contactId: 'b-3',
        assignedToUserId: 'user-b',
        title: 'Agendar llamada de descubrimiento',
        dueDate: new Date(Date.now() + 172_800_000).toISOString(),
        completed: false,
      },
    ],
    savedViews: [
      { id: 'bv-1', organizationId: 'org-b', name: 'Oportunidades retail', type: 'lead', status: 'Descubrimiento' },
      { id: 'bv-2', organizationId: 'org-b', name: 'Clientes VIP', type: 'client', status: 'Cerrado' },
    ],
  },
];
