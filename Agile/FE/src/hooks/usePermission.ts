import { useAuthStore } from "@/store";
import { isArray, isString } from "radash";

export function usePermission() {
  const authStore = useAuthStore();

  function hasPermission(permission?: Entity.RoleType | Entity.RoleType[]) {
    if (!permission) return true;

    const rolesCodes = Array.isArray(authStore.userInfoDatn?.rolesCodes)
      ? authStore.userInfoDatn.rolesCodes
      : [];

    if (!rolesCodes.length) return false;

    let has = rolesCodes.includes("QUAN_LY");
    if (!has) {
      if (isArray(permission)) has = permission.some((i) => rolesCodes.includes(i));

      if (isString(permission)) has = rolesCodes.includes(permission);
    }
    return has;
  }

  return {
    hasPermission,
  };
}
