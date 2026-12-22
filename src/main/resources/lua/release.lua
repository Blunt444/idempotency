local key = KEYS[1]
local callerId = ARGV[1]

local exists = redis.call("EXISTS", key) 

if exists == 0 then
    return 0;
end

local setterId = redis.call("HGET", key, "owner");

if callerId ~= setterId then
    return 0;
end

local state = redis.call("HGET", key, "state")

if state == "COMPLETED" then
    return 0;
end

redis.call("DEL", key)
return 1;