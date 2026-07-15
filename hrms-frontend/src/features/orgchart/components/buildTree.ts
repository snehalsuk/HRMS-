import type { EmployeeSummary } from '../../../types'

export interface OrgTreeNode {
  employee: EmployeeSummary
  children: OrgTreeNode[]
}

export function buildOrgTree(employees: EmployeeSummary[]): OrgTreeNode[] {
  const byId = new Map(employees.map((e) => [e.id, e]))
  const childrenByManager = new Map<number, EmployeeSummary[]>()

  for (const employee of employees) {
    if (employee.managerId != null && byId.has(employee.managerId)) {
      const siblings = childrenByManager.get(employee.managerId) ?? []
      siblings.push(employee)
      childrenByManager.set(employee.managerId, siblings)
    }
  }

  function toNode(employee: EmployeeSummary): OrgTreeNode {
    const children = (childrenByManager.get(employee.id) ?? []).map(toNode)
    return { employee, children }
  }

  const roots = employees.filter((e) => e.managerId == null || !byId.has(e.managerId))
  return roots.map(toNode)
}

/** Returns the set of employee ids that are ancestors of any employee whose name matches the query. */
export function findAncestorIdsMatching(tree: OrgTreeNode[], query: string): Set<number> {
  const ancestorIds = new Set<number>()
  const normalized = query.trim().toLowerCase()
  if (!normalized) return ancestorIds

  function visit(node: OrgTreeNode, path: number[]): boolean {
    const isMatch = node.employee.fullName.toLowerCase().includes(normalized)
    let childMatch = false
    for (const child of node.children) {
      if (visit(child, [...path, node.employee.id])) {
        childMatch = true
      }
    }
    if (isMatch || childMatch) {
      path.forEach((id) => ancestorIds.add(id))
      ancestorIds.add(node.employee.id)
      return true
    }
    return false
  }

  tree.forEach((root) => visit(root, []))
  return ancestorIds
}
