export function mapAuthUser(user: any): Entity.UserInformation {
  return {
    userId: user?.profileId,
    userCode: user?.username,
    accountId: user?.accountId,
    sessionId: user?.sessionId,
    profileId: user?.profileId,
    username: user?.username || '',
    fullName: user?.displayName || user?.fullName || '',
    phone: user?.phone,
    rolesNames: user?.roleName ? [user.roleName] : [],
    rolesCodes: user?.roleCode ? [user.roleCode] : [],
    roleCode: user?.roleCode,
    roleName: user?.roleName,
    actorType: user?.actorType,
    email: user?.email,
    pictureUrl: user?.avatar,
    roleSwitch: user?.roleCode,
    roleScreen: user?.roleCode === 'KHACH_HANG' ? 'CUSTOMER' : 'ADMIN',
  }
}

export function getUserInformation(source: any): Entity.UserInformation {
  return mapAuthUser(source)
}
